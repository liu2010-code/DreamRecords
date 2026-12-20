from pathlib import Path
import os, json, uuid, base64, io, zipfile
import numpy as np
from scipy.ndimage import gaussian_filter, distance_transform_edt, binary_erosion
from PIL import Image, ImageDraw
from collections import defaultdict

OUT=Path(__file__).resolve().parent
STEP=1/8
origin=np.array([-5.5,-3.5,0.]); shape=(88,62,56)
X,D,Z=np.meshgrid(*[a+(np.arange(n)+.5)*STEP for a,n in zip(origin,shape)], indexing='ij')
solid=np.zeros(shape,bool)
def profile(rows,flutes=0):
    # Height, centre X, lateral radius, centre depth, front radius, rear radius.
    rows=np.array(rows); heights=rows[:,0]; cx,rx,dc,fr,bk=[np.interp(Z,heights,col) for col in rows.T[1:]]
    theta=np.arctan2((D-dc)/np.where(D>dc,fr,bk),(X-cx)/rx)
    wave=flutes*(.35+.65*np.clip((4.5-Z)/3,0,1))*(.60*np.sin(13*theta+.6*Z)+.4*np.sin(19*theta-.22*Z))
    return ((X-cx)/rx)**2+((D-dc)/np.where(D>dc,fr,bk))**2 < ((1+wave)*((Z>=heights[0])&(Z<=heights[-1])))**2

def oval(cx,cd,cz,rx,rd,rz):return ((X-cx)/rx)**2+((D-cd)/rd)**2+((Z-cz)/rz)**2<=1

def stroke(points):
    out=np.zeros(shape,bool)
    for a,b in zip(points,points[1:]):
        a,b=np.array(a),np.array(b); delta=b[:3]-a[:3]; t=np.clip(((X-a[0])*delta[0]+(D-a[1])*delta[1]+(Z-a[2])*delta[2])/np.dot(delta,delta),0,1); r=a[3:]+(b[3:]-a[3:])*t[...,None];
        out|=((X-a[0]-t*delta[0])/r[...,0])**2+((D-a[1]-t*delta[1])/r[...,1])**2+((Z-a[2]-t*delta[2])/r[...,2])**2<=1
    return out
# Broad rock back and sloping shoulders. The skirt meets the ground directly.
solid |= profile([(0,0,4.84,-.32,2.42,2.59),(.35,0,4.66,-.37,2.2,2.65),(1.1,.04,4.35,-.38,1.92,2.55),(2.1,.04,3.99,-.36,1.83,2.29),(2.95,.05,3.65,-.36,1.72,2.11),(3.65,.07,3.3,-.36,1.61,1.89),(4.08,.06,2.95,-.34,1.45,1.70),(4.39,.04,2.38,-.32,1.27,1.55),(4.65,.03,1.52,-.29,1.15,1.4),(4.87,0,1.10,-.27,1.1,1.16),(5.25,0,.70,-.15,.8,.92)],.043)
# Cranium, brow, cheeks and beard modelled as overlapping stone volumes.
solid |= profile([(4.83,0,.83,.02,.95,1.23),(5.14,0,.94,.08,1.14,1.25),(5.55,0,1.03,.09,1.22,1.27),(6.03,0,1.08,.06,1.19,1.25),(6.35,0,1.02,.04,1.15,1.20),(6.57,0,.88,.04,1.08,1.10),(6.80,0,.57,.03,.84,.90),(6.96,0,.29,.01,.48,.55),(7,0,.10,.01,.16,.2)])
for s in [-1,1]:
    solid |= oval(s*1.10,.00,5.33,.49,.41,.58)
    solid &= ~oval(s*1.27,.36,5.31,.22,.25,.27)
    solid |= oval(s*1.28,.10,5.55,.33,.41,.22) | oval(s*1.20,.24,4.94,.23,.23,.18)
    solid |= stroke([(s*.10,1.18,6.28,.16,.16,.11),(s*.46,1.16,6.25,.17,.22,.115),(s*.76,1.01,6.16,.17,.18,.12),(s*.89,.84,6.01,.12,.13,.16)])
    solid |= oval(s*.55,1.04,5.72,.4,.27,.30)
    solid |= stroke([(s*.20,1.42,5.50,.16,.13,.13),(s*.41,1.40,5.34,.15,.16,.17),(s*.55,1.35,4.98,.18,.18,.21),(s*.65,1.35,4.60,.19,.19,.22),(s*.83,1.37,4.22,.20,.17,.21),(s*1.09,1.34,3.88,.15,.13,.15)])
solid |= stroke([(0,1.18,6.12,.17,.17,.16),(0,1.41,5.82,.20,.20,.19),(0,1.53,5.73,.24,.20,.13)])
for s in [-1,1]:solid|=oval(s*.2,1.43,5.68,.14,.19,.115)
solid |= oval(0,1.31,5.22,.39,.18,.12)
solid |= profile([(2.61,-.08,.14,1.25,.12,.15),(2.84,-.05,.55,1.25,.21,.39),(3.25,0,.93,1.21,.33,.47),(3.60,0,.92,1.24,.35,.52),(4.10,0,.75,1.24,.40,.58),(4.64,0,.56,1.22,.39,.62),(5.11,0,.39,1.21,.26,.45),(5.25,0,.31,1.18,.22,.37)],.05)
# Forward knee and low folded leg. Mantle hangs behind the knees.
solid |= profile([(0,3.24,1.56,1.13,1.56,1.81),(.33,3.19,1.49,1.13,1.47,1.64),(1.12,3.10,1.17,1.15,1.30,1.48),(1.81,3.04,.94,1.25,1.12,1.36),(2.29,2.96,.78,1.28,.96,1.15),(2.50,2.94,.53,1.30,.77,.88),(2.63,2.96,.28,1.31,.47,.61)],.05)
solid |= profile([(0,-.54,3.14,1.65,1.72,1.47),(.29,-.61,3.04,1.65,1.66,1.51),(.55,-.72,2.74,1.65,1.43,1.34),(.85,-1.05,2.09,1.56,1.20,1.33),(1.20,-1.35,1.20,1.37,.95,.99),(1.44,-1.62,.59,1.35,.64,.70)],.085)
for s in [-1,1]:
    # Wide outer folds curl forward from the elbows.
    dx=.24 if s<0 else 0
    solid |= stroke([(s*2.42,-.16,3.69,.67,.69,.57),(s*3.01,.10,3.19,.58,.72,.60),(s*3.11,.60,2.65,.61,.70,.53),(s*(2.79+dx),1.10,2.46,.66,.65,.51),(s*(2.42+dx),1.55,2.40,.48,.51,.44)])
# Hands, distinct knuckles and downturned fingers.
for cx,cd,cz in [(-1.24,2.01,2.30),(3.02,1.55,2.62)]:
    if cx<0:solid|=stroke([(-2.52,1.47,2.4,.54,.49,.48),(-1.94,1.76,2.35,.53,.52,.46),(-1.65,1.89,2.32,.4,.43,.39)])
    solid|=oval(cx,cd,cz,.58,.53,.29)
    for i in range(4):
        ox=(i-1.5)*.235; l=(.26,.38,.40,.29)[i];solid|=stroke([(cx+ox,cd+.16,cz+.02,.143,.16,.16),(cx+ox+.04,cd+.43,cz-.06,.137,.14,.14),(cx+ox+.06,cd+.52,cz-l,.115,.13,.13)])
    solid|=stroke([(cx-.38,cd+.01,cz,.19,.23,.18),(cx-.57,cd+.21,cz-.19,.15,.16,.16)])
# Stone armrest has two carved tapering supports and a real open bay.
for cx in [-4.04,-2.36]:
    solid|=profile([(0,cx,.39,2.09,.42,.48),(.15,cx,.42,2.09,.44,.49),(.28,cx,.27,2.09,.33,.4),(.68,cx,.35,2.09,.40,.45),(1.05,cx,.60,2.09,.5,.55),(1.42,cx,.78,2.09,.53,.59),(1.56,cx,.80,2.09,.52,.58)])
for lo,hi,w in [(1.43,1.57,1.98),(1.57,1.76,2.08),(1.76,1.85,2.02)]:
    solid|=(abs(X+2.64)<w)&(abs(D-2.03)<.64)&(Z>=lo)&(Z<hi)
# Fold ridges gather in the lap and spread onto the bedrock.
for i in range(4):
    x=-2.75+i*.95
    solid|=stroke([(x+.45,1.74,1.02+.08*np.cos(i),.22,.29,.15),(x+.19,2.29,.73,.21,.28,.16),(x-.13,2.74,.50,.21,.23,.15),(x-.38,3.01,.23,.19,.24,.15)])

# Project a palette-reduced reference onto the frontal carving. Reconstruct side/back colour in 3D.
ref=Path(os.environ['TEMP'])/'codex-clipboard-4bbe96af-3883-4b8f-9ad4-39efbaae3ded.jpg'
im=Image.open(ref).convert('RGB').resize((1933,1280)); mask=Image.new('L',im.size); poly=[(962,483),(1001,495),(1040,528),(1067,585),(1070,598),(1094,600),(1122,616),(1126,644),(1108,681),(1085,705),(1118,721),(1198,746),(1264,783),(1304,835),(1342,920),(1384,1017),(1430,1115),(1471,1165),(1404,1161),(1230,1152),(1120,1146),(1020,1158),(915,1154),(794,1159),(725,1153),(645,1148),(583,1156),(551,1147),(517,1159),(489,1157),(492,1053),(493,1028),(510,1019),(568,1010),(604,932),(647,845),(677,794),(722,763),(784,739),(828,721),(850,701),(834,692),(817,655),(815,628),(832,610),(860,593),(866,560),(885,531),(920,504)]
ImageDraw.Draw(mask).polygon(poly,fill=255); arr=np.asarray(im).astype(float); inside=binary_erosion(np.asarray(mask)>0,iterations=4); r,g,b=arr.transpose((2,0,1));inside &= ~((g>r*1.05)&(g>b*1.10)); dst,indices=distance_transform_edt(~inside,return_indices=True); refmap=gaussian_filter(arr[tuple(indices)],(2,2,0));
# Two texture pixels on each voxel face maintain native 16 px/block density.
rng=np.random.default_rng(613); noise=rng.normal(0,1,shape); coarse=gaussian_filter(noise,2)*16; fine=gaussian_filter(noise,.65)*3.0
frontmost=shape[1]-1-np.argmax(solid[:,::-1,:],axis=1)
def paint(ix,iy,iz,uoff,voff,axis_u,axis_v):
    coord=np.array([ix,iy,iz],float);coord[axis_u]+=uoff;coord[axis_v]+=voff
    x,d,z=(coord+.5)*STEP+origin; sx=int(np.clip(round(960+x*99.4),0,1932));sy=int(np.clip(round(1178-z*99.4),0,1279)); col=refmap[sy,sx]; l=col@[.299,.587,.114]; photo=(col-l)*.68+l*.82+22
    a=noise[ix,iy,iz]; v=coarse[ix,iy,iz];f=fine[ix,iy,iz];h= np.sin((x*51+d*67+z*29)*4)*2.8
    base=np.array([107,102,99])+v*7+f*6+h+(np.array([22,23,17]) if a>1.35 and v>.20 else 0)
    if z<.45 and v>0:base+=np.array([-5,0,-8])
    depth=(frontmost[ix,iz]-iy)*STEP; mix=np.clip(1-depth/1.1,0,1)*np.clip((d+.48)/.8,0,1)*np.clip(1-dst[sy,sx]/27,0,1)
    color=(1-mix)*base+mix*photo;return np.uint8(np.clip(np.round(color/4)*4,0,252))

# Consolidate adjacent occupied runs into editable cuboids without overlaps.
rects=defaultdict(list)
for k in range(shape[2]):
    spans=defaultdict(list)
    for i in range(shape[0]):
        bounds=np.flatnonzero(np.diff(np.r_[False,solid[i,:,k],False]));
        for a,b in zip(bounds[::2],bounds[1::2]):spans[(a,b)].append(i)
    for (a,b),cols in spans.items():
        for run in np.split(cols,np.flatnonzero(np.diff(cols)>1)+1):rects[(run[0],a,run[-1]+1,b)].append(k)
boxes=[]
for (x,y,xx,yy),layers in rects.items():
    for run in np.split(layers,np.flatnonzero(np.diff(layers)>1)+1):boxes.append(([x,y,run[0]],[xx,yy,run[-1]+1]))
# For each face, specify UV right and down in (x, depth, elevation).
frames={'south':(1,1,0,1,2,-1),'north':(1,-1,0,-1,2,-1),'east':(0,1,1,-1,2,-1),'west':(0,-1,1,1,2,-1),'up':(2,1,0,1,1,1),'down':(2,-1,0,1,1,-1)}
faces=[]; patches=[]; cube_faces=[{} for _ in boxes]; unit=2
for bi,(lo,hi) in enumerate(boxes):
    for key,(ax,sg,u,su,v,sv) in frames.items():
        adj=hi[ax] if sg>0 else lo[ax]-1; sl=[slice(a,b) for a,b in zip(lo,hi)];sl[ax]=adj
        if 0<=adj<shape[ax] and solid[tuple(sl)].all():continue
        w=hi[u]-lo[u];h=hi[v]-lo[v]; pixels=np.empty((h*unit,w*unit,3),np.uint8); p=np.array(lo);p[ax]=hi[ax]-1 if sg>0 else lo[ax];
        for row in range(h*unit):
            p[v]=lo[v]+row//unit if sv>0 else hi[v]-1-row//unit
            for col in range(w*unit):
                p[u]=lo[u]+col//unit if su>0 else hi[u]-1-col//unit
                pixels[row,col]=paint(*p,((col%unit+.5)/unit-.5)*su,((row%unit+.5)/unit-.5)*sv,u,v)
        tl=np.array(lo);tl[ax]=hi[ax] if sg>0 else lo[ax];tl[u]=lo[u] if su>0 else hi[u];tl[v]=lo[v] if sv>0 else hi[v];right=np.eye(3,dtype=int)[u]*su*w;down=np.eye(3,dtype=int)[v]*sv*h
        faces.append((bi,key,[tl,tl+down,tl+down+right,tl+right]));patches.append(pixels)
# Shelf packed UVs with one pixel of duplicated gutter on each side.
size=1024; atlas=Image.new('RGB',(size,size),(110,104,99));xx=yy=rowh=0;uvs=[None]*len(faces)
for i in sorted(range(len(faces)),key=lambda i:-patches[i].shape[0]):
    patch=patches[i];h,w=patch.shape[:2];
    if xx+w+2>size:xx=0;yy+=rowh;rowh=0
    assert yy+h+2<=size
    atlas.paste(Image.fromarray(np.pad(patch,((1,1),(1,1),(0,0)),mode='edge')),(xx,yy));uvs[i]=[xx+1,yy+1,xx+1+w,yy+1+h];xx+=w+2;rowh=max(rowh,h+2)
atlas.save(OUT/'granite.png',optimize=True)

def mc(p):
    x,d,z=np.asarray(p)*STEP+origin;return [x*16,z*16,d*16]
def aslist(p):return [float(x) for x in p]
mesh=[]
for (bi,key,points),uv in zip(faces,uvs):
    cube_faces[bi][key]={'uv':uv,'texture':0}; mesh.append([[(np.asarray(p)*STEP+origin).tolist() for p in points],uv])
(OUT/'surface.json').write_text(json.dumps(mesh,separators=(',',':')))
elements=[]; model=[]; groups=defaultdict(list)
for i,((lo,hi),fs) in enumerate(zip(boxes,cube_faces)):
    if not fs:continue
    a,b=mc(lo),mc(hi);uid=str(uuid.uuid5(uuid.NAMESPACE_OID,f'laojun.rock.{i}'));mid=(np.array(lo)+hi)*STEP/2+origin;x,d,z=mid
    name='眉目与头部' if z>=4.85 else '须髯与胸襟' if z>2.65 and abs(x)<1.25 and d>.6 else '扶几' if x<-1 and d>1.78 and z<1.85 else '膝与袍裾' if z<1.8 or x>2 and d>.75 else '肩袖与袍身'; groups[name].append(uid)
    elements.append({'name':f'{name} {i}','uuid':uid,'from':a,'to':b,'origin':[0,0,0],'type':'cube','box_uv':False,'faces':{k:fs.get(k,{'uv':[0,0,0,0],'texture':None}) for k in frames}})
    model.append({'from':[v/4+(0 if idx==1 else 8) for idx,v in enumerate(a)],'to':[v/4+(0 if idx==1 else 8) for idx,v in enumerate(b)],'faces':{k:{'uv':[v*16/size for v in f['uv']],'texture':'#stone'} for k,f in fs.items()}})
tex64=base64.b64encode((OUT/'granite.png').read_bytes()).decode(); groups=[{'name':n,'uuid':str(uuid.uuid5(uuid.NAMESPACE_OID,n)),'origin':[0,0,0],'isOpen':False,'children':c} for n,c in groups.items()];
bb={'meta':{'format_version':'4.10','model_format':'free','box_uv':False},'name':'老君岩','resolution':{'width':size,'height':size},'elements':elements,'outliner':groups,'textures':[{'name':'granite.png','id':'0','uuid':str(uuid.uuid5(uuid.NAMESPACE_OID,'laojun.tex')),'source':'data:image/png;base64,'+tex64,'width':size,'height':size,'uv_width':size,'uv_height':size} ]};(OUT/'laojunyan.bbmodel').write_text(json.dumps(bb,ensure_ascii=False,separators=(',',':')),encoding='utf8')
# Isolated 1.21.1 preview packs. An ordinary placeable armor stand carries the placement position and yaw.
def pack(name,version,files):
    with zipfile.ZipFile(OUT/name,'w',zipfile.ZIP_DEFLATED) as zp:
        files={'pack.mcmeta':{'pack':{'pack_format':version,'description':'老君岩 · 七格模型预览'}},**files}
        for path,val in files.items():zp.writestr(path,val if isinstance(val,(bytes,str)) else json.dumps(val,ensure_ascii=False,separators=(',',':')).encode())
assert all(-16<=c<=32 for e in model for k in ['from','to'] for c in e[k]);cmd=798231
pack('laojunyan-resources.zip',34,{'assets/laojun/textures/block/granite.png':(OUT/'granite.png').read_bytes(),'assets/laojun/models/item/statue.json':{'textures':{'stone':'laojun:block/granite','particle':'#stone'},'elements':model,'display':{'gui':{'rotation':[23,146,0],'translation':[0,-2,0],'scale':[.34,.34,.34]},'firstperson_righthand':{'rotation':[0,150,0],'scale':[.28,.28,.28]},'thirdperson_righthand':{'rotation':[0,180,0],'scale':[.23,.23,.23]}}},'assets/minecraft/models/item/armor_stand.json':{'parent':'minecraft:item/generated','textures':{'layer0':'minecraft:item/armor_stand'},'overrides':[{'predicate':{'custom_model_data':cmd},'model':'laojun:item/statue'}]}})
pack('laojunyan-placement.zip',48,{'data/minecraft/tags/function/tick.json':{'values':['laojun:tick']},'data/laojun/function/give.mcfunction':f'''give @s minecraft:armor_stand[minecraft:custom_model_data={cmd},minecraft:custom_name='{{"text":"老君岩","italic":false}}',minecraft:entity_data={{id:"minecraft:armor_stand",Tags:["laojun.anchor"],Invisible:1b,Marker:1b,NoGravity:1b}}] 1\n''','data/laojun/function/tick.mcfunction':'execute as @e[type=minecraft:armor_stand,tag=laojun.anchor] at @s run function laojun:place\n','data/laojun/function/place.mcfunction':f'''execute summon minecraft:item_display run function laojun:display\nkill @s\n''','data/laojun/function/display.mcfunction':f'''data merge entity @s {{Tags:["laojun.statue"],item_display:"none",view_range:2.5f,width:11f,height:7.5f,transformation:{{translation:[0f,2f,0f],left_rotation:[0f,0f,0f,1f],scale:[4f,4f,4f],right_rotation:[0f,0f,0f,1f]}},item:{{id:"minecraft:armor_stand",count:1,components:{{"minecraft:custom_model_data":{cmd}}}}}}}\ndata modify entity @s Rotation set from entity @e[type=minecraft:armor_stand,tag=laojun.anchor,sort=nearest,limit=1] Rotation\n'''})
pts=np.argwhere(solid);print('bounds',(pts.max(0)-pts.min(0)+1)*STEP,'edit cubes',len(elements),'faces',len(mesh),'atlas used',yy+rowh)

