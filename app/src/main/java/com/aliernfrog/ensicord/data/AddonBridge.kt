package com.aliernfrog.ensicord.data

data class AddonBridge(
    val ensi: UserBridge,
    val user: UserBridge,
    val showToast: (String) -> Unit,
    val sendMessage: (
        channelName: String,
        content: String
    ) -> Unit
) {
    companion object {
        data class UserBridge(
            val getName: () -> String,
            val getAvatarModel: () -> Any,
            val setName: (String) -> Unit,
            val setAvatarModel: (Any) -> Unit
        )
    }
}
