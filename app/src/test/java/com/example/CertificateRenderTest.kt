package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.test.core.app.ApplicationProvider
import com.example.certificate.CertificateRenderer
import com.example.certificate.CertificateTypefaces
import com.example.data.CertificateData
import com.example.data.CertificateTemplate
import com.example.data.CoursePreset
import com.example.data.GenderDua
import com.example.ui.CertificateViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CertificateRenderTest {

    @Test
    fun renderClassicAndRoyalTemplates_succeedsWithoutCrash() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val fonts = CertificateTypefaces.load(context)
        val bitmap = Bitmap.createBitmap(1160, 820, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        for (template in CertificateTemplate.entries) {
            for (gender in GenderDua.entries) {
                val data = CertificateData(
                    template = template,
                    gender = gender,
                    showStamp = true,
                )
                CertificateRenderer.render(canvas, data, fonts, customLogo = null, customStamp = null)
            }
        }
        assertTrue(bitmap.width == 1160 && bitmap.height == 820)
        bitmap.recycle()
    }

    @Test
    fun viewModel_updatesTemplatePresetAndReset() {
        val vm = CertificateViewModel()
        vm.selectTemplate(CertificateTemplate.ROYAL)
        vm.applyPreset(CoursePreset.TAJWEED)
        vm.selectGender(GenderDua.FEMALE)
        vm.setShowStamp(false)

        val updated = vm.certificate.value
        assertEquals(CertificateTemplate.ROYAL, updated.template)
        assertEquals(CoursePreset.TAJWEED, updated.selectedPreset)
        assertEquals(CoursePreset.TAJWEED.amharic, updated.courseAm)
        assertEquals(GenderDua.FEMALE, updated.gender)
        assertEquals(false, updated.showStamp)

        vm.resetForm()
        assertEquals("", vm.certificate.value.studentAm)
        assertEquals("", vm.certificate.value.certNo)
    }
}
