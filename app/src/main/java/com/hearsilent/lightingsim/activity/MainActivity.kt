package com.hearsilent.lightingsim.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.hearsilent.lightingsim.databinding.ActivityMainBinding
import com.hearsilent.lightingsim.extensions.dpToPixel
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    private lateinit var mBinding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(mBinding.root)

        setUpViews()
    }

    private fun setUpViews() {
        ViewCompat.setOnApplyWindowInsetsListener(mBinding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val dp24 = 24.dpToPixel.roundToInt()
            v.setPadding(
                systemBars.left + dp24,
                systemBars.top + dp24,
                systemBars.right + dp24,
                systemBars.bottom + dp24
            )
            insets
        }

        // Intensity Slider
        mBinding.sliderIntensity.addOnChangeListener { _, value, _ ->
            mBinding.lightingView.intensity = value
            mBinding.overlayView.intensity = value
            updateParameterText()
        }

        // Disperse Slider
        mBinding.sliderDisperse.addOnChangeListener { _, value, _ ->
            mBinding.lightingView.disperse = value
            mBinding.overlayView.disperse = value
            updateParameterText()
        }

        // Radius Slider
        mBinding.sliderRadius.addOnChangeListener { _, value, _ ->
            mBinding.lightingView.radius = value
            mBinding.overlayView.radius = value
            updateParameterText()
        }
    }

    private fun updateParameterText() {
        mBinding.textViewParam.text = String.format(
            Locale.getDefault(),
            "I : %.2f / D : %.2f / R : %.0f",
            mBinding.lightingView.intensity,
            mBinding.lightingView.disperse,
            mBinding.lightingView.radius
        )
    }
}