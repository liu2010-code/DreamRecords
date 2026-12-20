from pathlib import Path
import base64
import json
import zipfile
import uuid
import numpy as np
import xatlas
import fast_simplification
from scipy.ndimage import gaussian_filter, distance_transform_edt, map_coordinates
from skimage.measure import marching_cubes
from PIL import Image

here = Path(__file__).resolve().parent
original = here.parent
# Reuse the approved carving volumes and the original reference calibration.
source = (original / 'build_asset.py').read_text(encoding='utf-8-sig')
ctx = {'__file__': str(original / 'build_asset.py')}
exec(source.split('def paint(')[0], ctx)
solid, step, origin = (ctx[k] for k in ['solid','STEP','origin'])
pad = 5
volume = np.pad(solid.astype(float), pad)
idx = np.indices(volume.shape)
x, depth, z = (idx.transpose(1,2,3,0) * step + origin + (.5-pad)*step).transpose(3,0,1,2)
# Broader smoothing on the rock mantle, shorter radius at eyebrows, fingers and stone furniture.
carved = ((z > 4.75) & (depth > .45)) | ((z < 2.95) & (depth > 1.55))
detail = gaussian_filter(carved.astype(float), 1.1)
field = gaussian_filter(volume, .70) * (1-detail) + gaussian_filter(volume, .46) * detail
vertices, faces, _, _ = marching_cubes(field, level=.49, allow_degenerate=False)
vertices = (vertices - pad + .5) * step + origin
vertices, faces = fast_simplification.simplify(vertices, faces.astype(np.int32), target_count=3250, agg=4)
vertices[:,2] = np.maximum(vertices[:,2], .035)
vertices[:,2] -= vertices[:,2].min()
vertices[:,2] *= 7 / vertices[:,2].max()
# Axes for authoring and the game are X, elevation, forward. Ensure outward winding.
points = np.ascontiguousarray(vertices[:,[0,2,1]], dtype='float32')
faces = np.ascontiguousarray(faces, dtype='uint32')
a,b,c = points[faces].transpose(1,0,2)
if np.einsum('ij,ij->i', a, np.cross(b,c)).sum() < 0:
    faces = np.ascontiguousarray(faces[:,[0,2,1]])
triangles = points[faces]
face_normals = np.cross(triangles[:,1]-triangles[:,0], triangles[:,2]-triangles[:,0])
normals = np.zeros_like(points)
for column in faces.T:
    np.add.at(normals, column, face_normals)
normals /= np.maximum(np.linalg.norm(normals,axis=1,keepdims=True), 1e-10)

atlas = xatlas.Atlas()
atlas.add_mesh(points, faces, normals)
options = xatlas.PackOptions()
options.resolution = 512
options.padding = 3
atlas.generate(pack_options=options)
remap, mapped_faces, mapped_uv = atlas[0]
size = 512
pixels = np.zeros((size,size,3),np.uint8)
covered = np.zeros((size,size),bool)

def sample_color(position):
    x,z,d = position.T
    # Keep the natural stone's pixel scale independent of UV-chart orientation.
    coord = np.stack([x,d,z]); grid = (coord-origin[:,None])/step-.5
    ix,iy,iz = np.rint(grid).astype(int).clip(0, np.asarray(solid.shape)[:,None]-1)
    sx = np.clip(np.rint(960 + np.round(x*23)/23*99.4).astype(int),0,1932)
    sy = np.clip(np.rint(1178 - np.round(z*23)/23*99.4).astype(int),0,1279)
    col = ctx['refmap'][sy,sx]
    lum = col @ [.299,.587,.114]
    photo = (col-lum[:,None])*.70 + lum[:,None]*.83 + 21
    coarse = map_coordinates(ctx['coarse'],grid,order=1,mode='nearest')
    fine = ctx['fine'][ix,iy,iz]
    base = np.array([108,103,100]) + (coarse*8 + fine*5)[:,None]
    base += ((ctx['noise'][ix,iy,iz] > 1.3) & (coarse>.20))[:,None]*[16,17,13]
    front = map_coordinates(ctx['frontmost'].astype(float),grid[[0,2]],order=1,mode='nearest')
    fade = np.clip(1-np.maximum(0,front-grid[1])*step/1.16,0,1)*np.clip((d+.48)/.8,0,1)*np.clip(1-ctx['dst'][sy,sx]/27,0,1)
    return np.uint8(np.clip(np.rint((base*(1-fade[:,None])+photo*fade[:,None])/3)*3,0,255))

# Bake the same spatial stone texture into each chart, then bleed border pixels for mipmaps.
for tri,uvface in zip(triangles,mapped_faces):
    pixel_tri = mapped_uv[uvface] * size - .5
    low = np.maximum(0,np.floor(pixel_tri.min(0)).astype(int))
    high = np.minimum(size-1,np.ceil(pixel_tri.max(0)).astype(int))
    yy,xx = np.mgrid[low[1]:high[1]+1,low[0]:high[0]+1]
    u,v = pixel_tri[1:]-pixel_tri[0]
    det = u[0]*v[1]-u[1]*v[0]
    if abs(det)<1e-8: continue
    dx,dy = xx-pixel_tri[0,0],yy-pixel_tri[0,1]
    t,s = (dx*v[1]-dy*v[0])/det,(dy*u[0]-dx*u[1])/det
    inside = (t>=0)&(s>=0)&(t+s<=1)
    if not inside.any(): continue
    coords = tri[0]+t[inside,None]*(tri[1]-tri[0])+s[inside,None]*(tri[2]-tri[0])
    row,col = yy[inside],xx[inside]
    pixels[row,col] = sample_color(coords)
    covered[row,col] = True
nearest = distance_transform_edt(~covered, return_distances=False, return_indices=True)
Image.fromarray(pixels[tuple(nearest)]).save(here/'granite.png', optimize=True)

uv_faces = mapped_uv[mapped_faces]
np.savez(here/'sculpt.npz',points=points,faces=faces,uv=uv_faces)
def compact(data):
    return json.dumps(data,ensure_ascii=False,separators=(',',':'))
# Editable mesh for Blockbench, in sixteenths of a block.
uuid_for = lambda name: str(uuid.uuid5(uuid.NAMESPACE_OID,'laojun.carved.'+name))
eid = uuid_for('statue')
mesh = {'name':'老君岩','type':'mesh','uuid':eid,'origin':[0,0,0],
        'vertices':{f'v{i}':p.tolist() for i,p in enumerate(points*16)},'faces':{}}
for i,(face,uv) in enumerate(zip(faces,uv_faces)):
    ids=[f'v{key}' for key in face]
    mesh['faces'][f'f{i}']={'vertices':ids,'uv':dict(zip(ids,(uv*size).tolist())),'texture':0}
encoded=base64.b64encode((here/'granite.png').read_bytes()).decode()
blockbench = {'meta':{'format_version':'4.10','model_format':'free','box_uv':False},'name':'老君岩 · 石刻',
             'resolution':{'width':size,'height':size},'elements':[mesh],'outliner':[eid],
             'textures':[{'name':'granite.png','id':'0','uuid':uuid_for('granite'),'source':'data:image/png;base64,'+encoded,
             'width':size,'height':size,'uv_width':size,'uv_height':size}]}
(here/'laojunyan.bbmodel').write_text(compact(blockbench),encoding='utf8')

# Each occupied world cell owns its portion of the mesh. This gives normal chunk
# rendering, lighting, selection and collision without an oversized anchor model.
from itertools import product
from collections import defaultdict
import shutil
mod = 'dreamingofvisitingcoraltrees'
resources = here.parents[2] / 'src/main/resources'
assets = resources/'assets'/mod
models = assets/'models/block/laojunyan'
models.mkdir(exist_ok=True,parents=True)
texdir = assets/'textures/block'
shutil.copyfile(here/'granite.png',texdir/'laojunyan.png')
material = 'newmtl granite\nKd 1 1 1\nmap_Kd '+mod+':block/laojunyan\n'
(models/'granite.mtl').write_text(material,encoding='ascii')

def dump(path, data):
    path.parent.mkdir(exist_ok=True,parents=True)
    path.write_text(json.dumps(data,indent=2,ensure_ascii=False)+'\n',encoding='utf8')

def clip(poly, axis, plane, sign):
    result=[]
    for prev,curr in zip(poly[-1:]+poly[:-1],poly):
        a,b = sign*(prev[axis]-plane),sign*(curr[axis]-plane)
        if (a<0)!=(b<0): result.append(prev+(curr-prev)*(a/(a-b)))
        if b>=0: result.append(curr)
    return result

def obj_for(polygons, shift, scale=1.):
    positions,uvs,normal_ids,fs={},{},{},[]
    def index(store, values):
        key=tuple(round(float(n),6) for n in values)
        return store.setdefault(key,len(store)+1)
    for polygon in polygons:
        refs=[]
        for v in polygon:
            pi=index(positions,v[:3]*scale+shift); ti=index(uvs,[v[3],1-v[4]]); ni=index(normal_ids,v[5:])
            refs.append(f'{pi}/{ti}/{ni}')
        for j in range(1,len(refs)-1):fs.append(f'f {refs[0]} {refs[j]} {refs[j+1]}')
    rows=['mtllib granite.mtl','o statue']
    for key,store in [('v',positions),('vt',uvs),('vn',normal_ids)]:
        rows.extend(key+' '+' '.join(f'{n:.6f}' for n in record) for record in store)
    return '\n'.join(rows+['usemtl granite']+fs)+'\n'

pieces=defaultdict(list); whole=[]
for tri,face,uv in zip(triangles,faces,uv_faces):
    normal=np.cross(tri[1]-tri[0],tri[2]-tri[0]); mag=np.linalg.norm(normal)
    if mag<1e-7: continue
    # Mix local and vertex normals for the look of broad, hand-hewn stone planes.
    shading=normal/mag*.75+normals[face]*.25
    shading/=np.linalg.norm(shading,axis=1,keepdims=True)
    poly=np.column_stack([tri+[.5,0,.5],uv,shading]);whole.append(list(poly))
    l=np.floor(poly[:,:3].min(0)+1e-7).astype(int);h=np.maximum(l,np.ceil(poly[:,:3].max(0)-1e-7).astype(int)-1)
    for cell in product(*(range(a,b+1) for a,b in zip(l,h))):
        section=list(poly)
        for ax,num in enumerate(cell):
            section=clip(section,ax,num,1);section=clip(section,ax,num+1,-1)
        if len(section)>=3 and any(np.linalg.norm(np.cross(section[i][:3]-section[0][:3],section[i+1][:3]-section[0][:3]))>1e-7 for i in range(1,len(section)-1)):
            pieces[cell].append(section)
# Eighth-block authoring voxels supply half-block collision boxes, including
# enclosed interior cells that have no visible faces.
cell_masks=defaultdict(int)
for i,j,k in np.argwhere(solid):
    coord=(np.array([i,j,k])+.5)*step+origin
    x,y,z=coord[[0,2,1]]+[.5,0,.5]
    a,b,c=int(np.floor(x)),int(np.floor(y)),int(np.floor(z))
    bit=(int((x-a)*2)*4+int((y-b)*2)*2+int((z-c)*2))
    cell_masks[(a,b,c)] |= 1<<bit
root=(0,0,3); cells=[root]+sorted((set(cell_masks)|set(pieces))-{root}); layout=[]; variants={}

def obj_model(name):return {'loader':'neoforge:obj','model':mod+':models/block/laojunyan/'+name+'.obj','automatic_culling':False,'flip_v':True,'emissive_ambient':False,'textures':{'particle':mod+':block/laojunyan'}}
dump(models/'inside.json',{'textures':{'particle':mod+':block/laojunyan'},'elements':[]})
for idx,cell in enumerate(cells):
    a,b,c=cell; name=f'part_{idx}' if cell in pieces else 'inside'
    if cell in pieces:
        (models/(name+'.obj')).write_text(obj_for(pieces[cell],-np.array(cell)),encoding='ascii');dump(models/(name+'.json'),obj_model(name))
    layout.append([a,b,c-root[2],cell_masks.get(cell,255)])
    for direction,angle in [('south',0),('west',90),('north',180),('east',270)]:
        variants[f'facing={direction},part={idx}']={'model':mod+':block/laojunyan/'+name,'y':angle}
dump(assets/'blockstates/laojunyan.json',{'variants':variants})
dump(resources/'laojunyan/layout.json',layout)
(models/'item.obj').write_text(obj_for(whole,np.array([.45,.11,.45]),.1),encoding='ascii')
item=obj_model('item');item['display']={'gui':{'rotation':[4,0,0],'scale':[1,1,1]},'ground':{'scale':[.5,.5,.5]},'thirdperson_righthand':{'scale':[.55,.55,.55]},'firstperson_righthand':{'scale':[.6,.6,.6]}}
dump(assets/'models/item/laojunyan.json',item)
print(len(cells),'cells',len(pieces),'visible cells',points.min(0),points.max(0))
