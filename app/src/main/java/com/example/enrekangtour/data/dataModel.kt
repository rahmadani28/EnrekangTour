package com.example.enrekangtour.data

data class DestinationModel(
    val id: String ?= null,
    val img_url: String ?= null,
    val name: String ?= null,
    val location: String ?= null,
    val time: String ?= null,
    val rating: String ?= null,
    val description: String ?= null,
    val placeName: String ?= null,
    val placeId: String ?= null
)

data class CulinaryModel(
    val id: String ?= null,
    val img_url: String ?= null,
    val name: String ?= null,
    val description: String ?= null,
    val resto: String ?= null,
    val placeName: String ?= null,
    val placeId: String ?= null
)

data class User(
    val name:String ?= null,
    val email: String ?= null,
    val phone: String ?= null,
    val profileImg: String ?= null
)
