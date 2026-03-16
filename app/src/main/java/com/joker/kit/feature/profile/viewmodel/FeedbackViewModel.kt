package com.joker.kit.feature.profile.viewmodel

import com.joker.kit.core.base.viewmodel.BaseViewModel
import com.joker.kit.core.state.UserState
import com.joker.kit.core.util.toast.ToastUtils
import com.joker.kit.navigation.AppNavigator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * 问题反馈页面 ViewModel
 */
@HiltViewModel
class FeedbackViewModel @Inject constructor(
    navigator: AppNavigator,
    userState: UserState
) : BaseViewModel(
    navigator = navigator,
    userState = userState
) {
    fun submitFeedback(type: String, content: String, contact: String) {
        if (content.isBlank()) {
            ToastUtils.show("请填写问题描述")
            return
        }
        val finalType = type.ifBlank { "其他问题" }
        val finalContact = contact.ifBlank { "未填写" }
        // 这里可替换为真实上报接口调用
        ToastUtils.show("已提交：$finalType（联系方式：$finalContact）")
        navigateBack()
    }
}
