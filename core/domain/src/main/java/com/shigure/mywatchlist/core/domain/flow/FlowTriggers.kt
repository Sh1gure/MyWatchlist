package com.shigure.mywatchlist.core.domain.flow

import kotlinx.coroutines.flow.MutableSharedFlow

fun refreshableTrigger(): MutableSharedFlow<Unit> = MutableSharedFlow<Unit>(replay = 1).apply {
    tryEmit(Unit)
}

fun MutableSharedFlow<Unit>.refresh() {
    tryEmit(Unit)
}
