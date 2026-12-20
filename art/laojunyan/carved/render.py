from pathlib import Path
import bpy
import numpy as np
from mathutils import Vector

out = Path(bpy.data.filepath).parent / 'carved'
scene = bpy.context.scene
asset = next(obj for obj in scene.objects if obj.name.startswith('老君岩'))
with np.load(out/'sculpt.npz') as source:
    points, faces, uv = (source[key].copy() for key in ['points','faces','uv'])
mesh = bpy.data.meshes.new('老君岩 · 石刻')
vertices = points[:,[0,2,1]].copy()
vertices[:,1] *= -1
mesh.from_pydata(vertices.tolist(), [], faces.tolist())
mesh.update()
layer = mesh.uv_layers.new(name='Granite')
uv[:,:,1] = 1-uv[:,:,1]
layer.data.foreach_set('uv',uv.reshape(-1).tolist())
for polygon in mesh.polygons:
    polygon.use_smooth = False
material = asset.active_material.copy()
node = next(node for node in material.node_tree.nodes if node.type == 'TEX_IMAGE')
node.image = bpy.data.images.load(str(out/'granite.png'))
node.image.pack()
asset.data = mesh
mesh.materials.append(material)
asset.name = '老君岩 · 石刻 · 7 blocks'
bpy.ops.object.select_all(action='DESELECT')
asset.select_set(True)
bpy.context.view_layer.objects.active = asset
bpy.ops.outliner.orphans_purge(do_recursive=True)
bpy.ops.export_scene.gltf(filepath=str(out/'laojunyan.glb'),export_format='GLB',use_selection=True)
scene.camera.location=(0,-25,5.3)
scene.camera.rotation_euler=(Vector((0,0,3.22))-scene.camera.location).to_track_quat('-Z','Y').to_euler()
scene.render.filepath = str(out/'preview.png')
bpy.ops.wm.save_as_mainfile(filepath=str(out/'laojunyan.blend'))
bpy.ops.render.render(write_still=True)
camera = scene.camera
camera.location = (0,-25,5.3)
camera.rotation_euler = (Vector((0,0,3.22))-camera.location).to_track_quat('-Z','Y').to_euler()
camera.data.ortho_scale = 12.5
scene.render.resolution_x,scene.render.resolution_y = 1100,785
scene.render.filepath = str(out/'front.png')
bpy.ops.render.render(write_still=True)

