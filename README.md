# FIELDIX

Android field geology data collection application.

## Current foundation
- Native Android app using Kotlin and Jetpack Compose
- Dark professional theme
- Six approved data sections
- Recorded Points entry point
- About screen with publisher details

## Publisher
- Type: Individual
- Name: V.Momen
- Trade name: FIELDIX
- Email: vahidmomen70@gmail.com
- Website: Not defined

## Planned implementation stages
Offline data storage, GPS/UTM capture, reference lists, editing recorded points, Excel 97-2003 export, and hybrid licensing.

## Coordinate reference and GPS capture
- Horizontal coordinates are calculated from the device GPS latitude/longitude using WGS 84 / UTM.
- UTM zone is selected automatically from the current longitude, including Norway and Svalbard zone exceptions.
- X_UTM and Y_UTM are stored in metres with two decimal places.
- Z_UTM is populated from the Android GPS altitude value (WGS 84 ellipsoidal height), in metres.
- GPS is requested only when the user taps the "دریافت مختصات GPS" button; foreground location permission is requested at runtime.
- The selected UTM zone/hemisphere and reported horizontal accuracy are shown to the user. The zone is not added as an Excel column.
