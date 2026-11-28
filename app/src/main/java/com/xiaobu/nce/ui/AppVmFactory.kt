package com.xiaobu.nce.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/** 简单 ViewModel 工厂，避免为每个 VM 写一个 Factory 类 */
class AppVmFactory(private val builder: () -> ViewModel) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = builder() as T
}
