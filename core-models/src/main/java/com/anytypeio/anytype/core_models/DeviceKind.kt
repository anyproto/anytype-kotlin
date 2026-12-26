package com.anytypeio.anytype.core_models

/**
 * The kind of the device the app runs on, as the middleware lists it among the devices of the
 * account. [UNKNOWN] lets the middleware decide: on a mobile build it takes a phone.
 */
enum class DeviceKind { UNKNOWN, PHONE, TABLET }
