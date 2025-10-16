package com.example.learnexplicitintent

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Message(val text: String, val sender: String) : Parcelable
