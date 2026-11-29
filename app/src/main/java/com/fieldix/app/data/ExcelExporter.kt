package com.fieldix.app.data

import android.content.Context
import android.net.Uri
import jxl.Workbook
import jxl.WorkbookSettings
import jxl.write.Label
import jxl.write.WritableSheet
import jxl.write.WritableWorkbook

/**
 * Exports all six FIELDIX data tables to a real BIFF8 .xls workbook.
 * Every value is written as text to preserve identifiers, leading zeroes,
 * Jalali dates and the exact contents entered in the field.
 */
suspend fun exportFieldixXls(
    context: Context,
    dao: FieldixDao,
    destination: Uri
) {
    val output = context.contentResolver.openOutputStream(destination)
        ?: throw IllegalStateException("امکان ایجاد فایل خروجی وجود ندارد.")

    var workbook: WritableWorkbook? = null
    try {
        val settings = WorkbookSettings().apply { setEncoding("UTF-8") }
        workbook = Workbook.createWorkbook(output, settings)

        val waypoints = dao.getWaypoints()
        val lithology = dao.getAllLithology()
        val minAlt = dao.getAllMinAlt()
        val structural = dao.getAllStructural()
        val faults = dao.getAllFaults()
        val samples = dao.getAllSampleDesc()

        val wpSheet = workbook.createSheet("WP & CS", 0)
        writeRow(wpSheet, 0, listOf("FID", "WPT_NO", "Date", "Geologist", "Profile_No", "X_UTM", "Y_UTM", "Z_UTM"))
        waypoints.forEachIndexed { index, row ->
            writeRow(wpSheet, index + 1, listOf("", row.wptNo, row.date, row.geologist, row.profileNo, row.xUtm, row.yUtm, row.zUtm))
        }

        val lithSheet = workbook.createSheet("Lithology", 1)
        writeRow(lithSheet, 0, listOf("Lithology", "Colour", "Colour Modifier", "Contact"))
        lithology.forEachIndexed { index, row ->
            writeRow(lithSheet, index + 1, listOf(row.lithology, row.colour, row.colourModifier, row.contact))
        }

        val minSheet = workbook.createSheet("MIN & ALT", 2)
        writeRow(minSheet, 0, listOf("Mineralization", "Alt_Weak", "Alt_Modrate", "Alt_Strong"))
        minAlt.forEachIndexed { index, row ->
            writeRow(minSheet, index + 1, listOf(row.mineralization, row.altWeak, row.altModerate, row.altStrong))
        }

        val structuralSheet = workbook.createSheet("Structural", 3)
        writeRow(structuralSheet, 0, listOf("Structure", "Azimuth", "Dip", "DDirection", "Length", "Thickness"))
        structural.forEachIndexed { index, row ->
            writeRow(structuralSheet, index + 1, listOf(row.structure, row.azimuth, row.dip, row.dipDirection, row.length, row.thickness))
        }

        val faultSheet = workbook.createSheet("Fault", 4)
        writeRow(faultSheet, 0, listOf("Type_Fault", "Azim_Fault", "Dip_Fault", "Dddirection_Fault", "Rake"))
        faults.forEachIndexed { index, row ->
            writeRow(faultSheet, index + 1, listOf(row.typeFault, row.azimuth, row.dip, row.dipDirection, row.rake))
        }

        val sampleSheet = workbook.createSheet("SMP & DESC", 5)
        writeRow(sampleSheet, 0, listOf("Sample ID", "Anlz_Typ", "Prop_BH/TR", "Pic_Num", "Describe"))
        samples.forEachIndexed { index, row ->
            writeRow(sampleSheet, index + 1, listOf(row.sampleId, row.analysisType, row.property, row.picNum, row.description))
        }

        workbook.write()
    } finally {
        try {
            workbook?.close()
        } finally {
            output.close()
        }
    }
}

private fun writeRow(sheet: WritableSheet, rowIndex: Int, values: List<String>) {
    values.forEachIndexed { columnIndex, value ->
        sheet.addCell(Label(columnIndex, rowIndex, value))
    }
}
