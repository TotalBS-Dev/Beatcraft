use beatcraft_renderlib::shader_data::InstanceData;

/// Describes a mesh that java can use in rendering.
pub struct MeshData {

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

