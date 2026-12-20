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
field = gaussian_filter(volume, 1.10) * (1-detail) + gaussian_filter(volume, .71) * detail
vertices, faces, _, _ = marching_cubes(field, level=.49, allow_degenerate=False)
vertices = (vertices - pad + .5) * step + origin
vertices, faces = fast_simplification.simplify(vertices, faces.astype(np.int32), target_count=5200, agg=4)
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
uuid_for = lambda name: str(uuid.uuid5(uuid.NAMESPACE_OID,'laojun.rounded.'+name))
eid = uuid_for('statue')
mesh = {'name':'老君岩','type':'mesh','uuid':eid,'origin':[0,0,0],
        'vertices':{f'v{i}':p.tolist() for i,p in enumerate(points*16)},'faces':{}}
for i,(face,uv) in enumerate(zip(faces,uv_faces)):
    ids=[f'v{key}' for key in face]
    mesh['faces'][f'f{i}']={'vertices':ids,'uv':dict(zip(ids,(uv*size).tolist())),'texture':0}
encoded=base64.b64encode((here/'granite.png').read_bytes()).decode()
blockbench = {'meta':{'format_version':'4.10','model_format':'free','box_uv':False},'name':'老君岩 · 圆雕',
             'resolution':{'width':size,'height':size},'elements':[mesh],'outliner':[eid],
             'textures':[{'name':'granite.png','id':'0','uuid':uuid_for('granite'),'source':'data:image/png;base64,'+encoded,
             'width':size,'height':size,'uv_width':size,'uv_height':size}]}
(here/'laojunyan.bbmodel').write_text(compact(blockbench),encoding='utf8')
# The existing placement pack applies a 4x display scale and a 2-block Y offset.
obj = ['mtllib statue.mtl','o Laojun']
for p in points/4+[.5,0,.5]: obj.append('v %.7f %.7f %.7f' % tuple(p))
for u,v in mapped_uv: obj.append('vt %.7f %.7f' % (u,1-v))
for n in normals: obj.append('vn %.7f %.7f %.7f' % tuple(n))
obj.append('usemtl granite')
for verts,tex in zip(faces,mapped_faces):
    obj.append('f '+' '.join(f'{vi+1}/{ti+1}/{vi+1}' for vi,ti in zip(verts,tex)))
with zipfile.ZipFile(original/'laojunyan-resources.zip') as old, zipfile.ZipFile(here/'laojunyan-rounded-neoforge.zip','w',zipfile.ZIP_DEFLATED) as new:
    for name in old.namelist():
        data = old.read(name)
        if name.endswith('/statue.json'):
            settings = json.loads(data)
            settings.pop('elements')
            settings.update({'loader':'neoforge:obj','model':'laojun:models/item/statue.obj','flip_v':True,'automatic_culling':False,'emissive_ambient':False})
            data=compact(settings).encode()
        elif name.endswith('/granite.png'): data=(here/'granite.png').read_bytes()
        new.writestr(name,data)
    new.writestr('assets/laojun/models/item/statue.obj','\n'.join(obj)+'\n')
    new.writestr('assets/laojun/models/item/statue.mtl','newmtl granite\nKd 1 1 1\nmap_Kd laojun:block/granite\n')
print('Triangles',len(faces),'block dimensions X,Y,Z',np.ptp(points,axis=0),'atlas coverage',covered.mean())
