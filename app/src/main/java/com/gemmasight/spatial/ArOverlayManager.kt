package com.gemmasight.spatial

import android.content.Context
import android.util.Log
import com.google.ar.core.Anchor
import com.google.ar.core.Config
import com.google.ar.core.HitResult
import com.google.ar.core.Plane
import com.google.ar.core.Session
import com.google.ar.core.TrackingState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * ArOverlayManager handles the ARCore session and provides methods for anchoring
 * AI detections in 3D world space.
 */
open class ArOverlayManager(private val context: Context?) {

    private var arSession: Session? = null
    
    // AR State
    private val _isTracking = MutableStateFlow(false)
    val isTracking: StateFlow<Boolean> = _isTracking

    private val activeAnchors = mutableListOf<Anchor>()

    /**
     * Initializes the ARCore session and configures it for environmental understanding.
     */
    open fun initializeSession() {
        try {
            arSession = Session(context!!)
            val config = Config(arSession)
            config.updateMode = Config.UpdateMode.LATEST_CAMERA_IMAGE
            config.planeFindingMode = Config.PlaneFindingMode.HORIZONTAL_AND_VERTICAL
            config.focusMode = Config.FocusMode.AUTO
            arSession?.configure(config)
            
            Log.d(TAG, "ARCore Session initialized")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize ARCore Session", e)
        }
    }

    /**
     * Resumes the ARCore session.
     */
    open fun resume() {
        try {
            arSession?.resume()
            _isTracking.value = true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to resume ARCore Session", e)
        }
    }

    /**
     * Pauses the ARCore session.
     */
    open fun pause() {
        arSession?.pause()
        _isTracking.value = false
    }

    /**
     * Creates an anchor at a specific 2D pixel coordinate (X, Y) if a plane is detected.
     * This bridges Gemma 4's 2D bounding boxes with 3D physical space.
     */
    open fun anchorAtScreenPoint(x: Float, y: Float): Anchor? {
        val session = arSession ?: return null
        val frame = session.update()
        
        // Raycast from 2D screen point to find a 3D intersection with a plane
        val hitResults = frame.hitTest(x, y)
        for (hit in hitResults) {
            val trackable = hit.trackable
            if (trackable is Plane && trackable.isPoseInPolygon(hit.hitPose) && 
                hit.trackable.trackingState == TrackingState.TRACKING) {
                
                val anchor = hit.createAnchor()
                activeAnchors.add(anchor)
                return anchor
            }
        }
        return null
    }

    /**
     * Clears all active anchors from the scene.
     */
    fun clearAnchors() {
        activeAnchors.forEach { it.detach() }
        activeAnchors.clear()
    }

    /**
     * Closes the session and releases resources.
     */
    fun close() {
        arSession?.close()
        arSession = null
    }

    companion object {
        private const val TAG = "ArOverlayManager"
    }
}
