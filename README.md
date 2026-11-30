# FIELDIX

Android field geology data collection application.

## Current foundation
- Native Android app using Kotlin and Jetpack Compose
- Dark professional theme
- One unified point-entry form containing all six approved data sections
- One Room record and one Excel row per WPT_NO
- A single final save that stores all section values together
- Recorded Points entry point
- About screen with publisher details

## Publisher
- Type: Individual
- Name: V.Momen
- Trade name: FIELDIX
- Email: vahidmomen70@gmail.com
- Website: Not defined

## Planned implementation stages
USGS.xlsx reference-list autocomplete remains pending the source workbook being added to the repository. Existing multi-table Room data is migrated into the unified point table; legacy tables are retained for compatibility.

## Coordinate reference and GPS capture
- Horizontal coordinates are calculated from the device GPS latitude/longitude using WGS 84 / UTM.
- UTM zone is selected automatically from the current longitude, including Norway and Svalbard zone exceptions.
- X_UTM and Y_UTM are stored in metres with two decimal places.
- Z_UTM is populated from the Android GPS altitude value (WGS 84 ellipsoidal height), in metres.
- GPS is requested only when the user taps the "دریافت مختصات GPS" button; foreground location permission is requested at runtime.
- The selected UTM zone/hemisphere and reported horizontal accuracy are shown to the user. The zone is not added as an Excel column.
