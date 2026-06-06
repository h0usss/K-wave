package com.cdlzrn.kwave.presentation.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdlzrn.kwave.Graph.authUserIdLong
import com.cdlzrn.kwave.Graph.purchaseRepository
import com.cdlzrn.kwave.data.model.PurchaseItemData
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@RequiresApi(Build.VERSION_CODES.O)
class MyPurchaseViewModel : ViewModel() {

    val purchasesState: StateFlow<List<PurchaseItemData>> = purchaseRepository
        .getPurchaseItemsByUser(authUserIdLong)
        .map { list ->
            // Сортировка: сначала без отзыва (rating == null), потом с отзывом
            list.sortedWith(compareBy({ it.rating != null }, { -it.purchaseId }))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
