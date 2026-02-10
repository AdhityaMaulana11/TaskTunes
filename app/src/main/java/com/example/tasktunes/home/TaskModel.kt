package com.example.tasktunes.home

import java.io.Serializable

data class TaskModel(
    val id: String,
    val title: String,
    val focusTime: Int,
    val breakTime: Int,
    val musicTitle: String,
    val musicUri: String? = null,
    val cycleCount: Int = 0,
    val timeElapsed: String = "0 mins elapsed"
) : Serializable