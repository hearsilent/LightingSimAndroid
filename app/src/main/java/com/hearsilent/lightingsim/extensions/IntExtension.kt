package com.hearsilent.lightingsim.extensions

import android.content.res.Resources.getSystem
import android.util.TypedValue

val Int.dpToPixel: Float get() = this * getSystem().displayMetrics.density