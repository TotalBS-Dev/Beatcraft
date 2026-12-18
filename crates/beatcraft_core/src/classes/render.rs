use beatcraft_renderlib::shader_data::{InstanceData, MeshData};
use glam::Vec4;
use slotmap::{new_key_type, SlotMap};

new_key_type! {
    pub struct MeshId;
}

impl From<u64> for MeshId {
    fn from(value: u64) -> Self {
        MeshId::from(slotmap::KeyData::from_ffi(value))
    }
}

impl From<i64> for MeshId {
    fn from(value: i64) -> Self {
        MeshId::from(slotmap::KeyData::from_ffi(value as u64))
    }
}

impl From<MeshId> for u64 {
    fn from(value: MeshId) -> Self {
        value.0.as_ffi()
    }
}

impl From<MeshId> for i64 {
    fn from(value: MeshId) -> Self {
        value.0.as_ffi() as i64
    }
}

pub struct MeshStorage {
    meshes: SlotMap<MeshId, MeshData>,
    atlas_map: ahash::HashMap<u64, Vec4>,
}

/// Represents the current drawn beatmap frame.
pub struct FrameData {
    pub color_note_instances: Box<[InstanceData]>,
    pub bomb_instances: Box<[InstanceData]>,
    pub obstacle_instances: Box<[InstanceData]>,
    pub chain_head_instances: Box<[InstanceData]>,
    pub chain_link_instances: Box<[InstanceData]>,
    pub arc_instances: Box<[InstanceData]>,
}


impl MeshStorage {
    pub fn register(&mut self, mesh: MeshData) -> MeshId {
        self.meshes.insert(mesh)
    }

    pub fn clear_all(&mut self) {
        self.meshes.clear();
    }

}






