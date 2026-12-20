from pathlib import Path
import bpy, json, math
from mathutils import Vector
root=Path(bpy.context.scene['laojun_path'])
bpy.ops.object.select_all(action='SELECT'); bpy.ops.object.delete(use_global=False)
scene=bpy.context.scene
src=json.loads((root/'surface.json').read_text()); verts=[]; polys=[]; uvlist=[]; lookup={}
for pts,(x1,y1,x2,y2) in src:
    inds=[]
    for x,d,z in pts:
        pt=(x,-d,z)
        if pt not in lookup:lookup[pt]=len(verts);verts.append(pt)
        inds.append(lookup[pt])
    polys.append(inds);uvlist.extend([(x1/1024,1-y1/1024),(x1/1024,1-y2/1024),(x2/1024,1-y2/1024),(x2/1024,1-y1/1024)])
mesh=bpy.data.meshes.new('Laojun · hewn granite');mesh.from_pydata(verts,[],polys); mesh.update();uv=mesh.uv_layers.new(name='Stone atlas');uv.data.foreach_set('uv',[t for v in uvlist for t in v]); ob=bpy.data.objects.new('老君岩 · 7 blocks',mesh);scene.collection.objects.link(ob)
mat=bpy.data.materials.new('花岗岩 | Granite');mat.use_nodes=True;bs=mat.node_tree.nodes.get('Principled BSDF');bs.inputs['Roughness'].default_value=.98;bs.inputs['Specular IOR Level'].default_value=.16;tex=mat.node_tree.nodes.new('ShaderNodeTexImage');tex.image=bpy.data.images.load(str(root/'granite.png'));tex.image.pack();tex.interpolation='Closest';mat.node_tree.links.new(tex.outputs['Color'],bs.inputs['Base Color']);ob.data.materials.append(mat)
bpy.context.view_layer.objects.active=ob;ob.select_set(True);bpy.ops.export_scene.gltf(filepath=str(root/'laojunyan.glb'),export_format='GLB',use_selection=True,export_yup=True)
bpy.ops.mesh.primitive_plane_add(size=200,location=(0,0,-.012));floor=bpy.context.object;floor.name='Studio ground';fm=bpy.data.materials.new('Pine-grey backdrop');fm.use_nodes=True;fm.node_tree.nodes.get('Principled BSDF').inputs['Base Color'].default_value=(.067,.087,.079,1);fm.node_tree.nodes.get('Principled BSDF').inputs['Roughness'].default_value=.99;floor.data.materials.append(fm)
def aim(ob,to):ob.rotation_euler=(Vector(to)-ob.location).to_track_quat('-Z','Y').to_euler()
def light(name,loc,power,size,col):
    data=bpy.data.lights.new(name,'AREA');data.energy=power;data.shape='DISK';data.size=size;data.color=col;ob=bpy.data.objects.new(name,data);scene.collection.objects.link(ob);ob.location=loc;aim(ob,(0,0,2.8))
light('Daylight',(-7,-8,13),2050,9,(1,.91,.78));light('Sky fill',(7,-9,8),1300,9,(.82,.91,1));light('Stone rim',(2,6,11),2350,7,(1,.89,.73))
scene.world.use_nodes=True;scene.world.node_tree.nodes.get('Background').inputs[0].default_value=(.44,.52,.56,1);scene.world.node_tree.nodes.get('Background').inputs[1].default_value=.40
bpy.ops.object.camera_add(location=(8,-24,8.4));cam=bpy.context.object;scene.camera=cam;cam.data.type='ORTHO';cam.data.ortho_scale=12.7;aim(cam,(0,0,3.1));scene.render.engine='CYCLES';scene.cycles.samples=12;scene.cycles.use_denoising=True;scene.render.resolution_x=1320;scene.render.resolution_y=980;scene.render.resolution_percentage=100;scene.view_settings.view_transform='AgX';scene.render.image_settings.file_format='PNG';scene.render.filepath=str(root/'preview.png');scene.render.threads_mode='FIXED';scene.render.threads=12
for scr in bpy.data.screens:
    for area in scr.areas:
        if area.type=='VIEW_3D':area.spaces.active.region_3d.view_perspective='CAMERA';area.spaces.active.shading.color_type='TEXTURE';area.spaces.active.overlay.show_overlays=False
bpy.ops.object.select_all(action='DESELECT');ob.select_set(True);bpy.context.view_layer.objects.active=ob
bpy.ops.wm.save_as_mainfile(filepath=str(root/'laojunyan.blend'));print(ob.dimensions[:])
