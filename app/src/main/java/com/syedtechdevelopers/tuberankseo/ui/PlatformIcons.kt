package com.syedtechdevelopers.tuberankseo.ui

import com.syedtechdevelopers.tuberankseo.R
import com.syedtechdevelopers.tuberankseo.data.Platform

/**
 * Round platform icons shown in the tabs, history and result header.
 * These are our own neutral drawings (video, short video, camera, people) –
 * never the platforms' official logos, so the app can't be mistaken for an official app.
 */
fun Platform.icon(): Int = when (this) {
    Platform.YouTube -> R.drawable.pf_video
    Platform.TikTok -> R.drawable.pf_shorts
    Platform.Instagram -> R.drawable.pf_photo
    Platform.Facebook -> R.drawable.pf_social
}
