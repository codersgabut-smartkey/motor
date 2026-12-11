package com.sarama.motor.ui.components

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.view.MotionEvent
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.sarama.motor.ui.theme.isCockpitDarkTheme
import java.util.Locale

/**
 * Interactive zero-dependency OpenStreetMap slippy-tile preview for the saved parking spot.
 * - Free forever (no Google Maps API key / billing required).
 * - Supports drag/pan, zoom (+/-), recenter, pulsing vehicle pin, and GPS accuracy circle.
 * - In compact cockpit mode (`interactive = false`), avoids intercepting vertical scroll gestures
 *   and opens the full sheet when tapped.
 * - Automatically adapts to Dark & Light Mode and disposes cleanly when closed (0% idle power).
 */
@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun ParkingInteractiveMapView(
    latitude: Double,
    longitude: Double,
    accuracyMeters: Float,
    label: String,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    mapHeight: Dp = 195.dp,
    onTapMap: (() -> Unit)? = null
) {
    val isDark = isCockpitDarkTheme()
    val safeLabel = remember(label) {
        label.replace("<", "").replace(">", "").replace("\"", "").replace("'", "").take(32)
    }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var tileErrorSeen by remember { mutableStateOf(false) }

    val mapHtml = remember(latitude, longitude, accuracyMeters, safeLabel, isDark, interactive) {
        buildParkingMapHtml(
            lat = latitude,
            lon = longitude,
            accuracyM = accuracyMeters.coerceIn(3f, 200f),
            label = safeLabel,
            isDark = isDark,
            initialZoom = if (interactive) 16 else 15
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }

    val containerShape = RoundedCornerShape(if (interactive) 18.dp else 14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (mapHeight != Dp.Unspecified) {
                    Modifier.height(mapHeight)
                } else {
                    Modifier.fillMaxSize()
                }
            )
            .clip(containerShape)
            .background(if (isDark) Color(0xFF0E1622) else Color(0xFFE7EEF5))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                shape = containerShape
            )
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = android.view.ViewGroup.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(if (isDark) AndroidColor.parseColor("#0E1622") else AndroidColor.parseColor("#E7EEF5"))
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = false
                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                    settings.userAgentString = "BikoraSmartKey-Android/2.6 (InteractiveParkingMap)"
                    settings.builtInZoomControls = false
                    settings.displayZoomControls = false
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    if (interactive) {
                        // Prevent ModalBottomSheet from stealing vertical drag gestures while panning the map
                        setOnTouchListener { v, event ->
                            when (event.actionMasked) {
                                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                                    v.parent?.requestDisallowInterceptTouchEvent(true)
                                }
                                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                    v.parent?.requestDisallowInterceptTouchEvent(false)
                                }
                            }
                            false
                        }
                    } else {
                        setOnTouchListener { _, _ -> false }
                    }
                    webViewClient = object : WebViewClient() {
                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            if (request?.url?.host?.contains("openstreetmap") == true) {
                                tileErrorSeen = true
                            }
                        }
                    }
                    loadDataWithBaseURL("https://bikora.local/", mapHtml, "text/html", "UTF-8", null)
                    webViewRef = this
                }
            },
            update = { view ->
                if (view.tag != mapHtml) {
                    view.tag = mapHtml
                    tileErrorSeen = false
                    view.loadDataWithBaseURL("https://bikora.local/", mapHtml, "text/html", "UTF-8", null)
                }
            }
        )

        // In compact cockpit preview mode, overlay a click target so tapping opens the full sheet without blocking vertical scroll
        if (!interactive && onTapMap != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onTapMap)
            )
        }

        // Native Material3 Zoom & Recenter Controls (shown in full interactive mode)
        if (interactive) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                MapOverlayTextButton(
                    symbol = "+",
                    isDark = isDark,
                    onClick = { webViewRef?.evaluateJavascript("window.bikoraMap && window.bikoraMap.zoomIn();", null) }
                )
                MapOverlayTextButton(
                    symbol = "−",
                    isDark = isDark,
                    onClick = { webViewRef?.evaluateJavascript("window.bikoraMap && window.bikoraMap.zoomOut();", null) }
                )
                MapOverlayControlButton(
                    icon = Icons.Filled.MyLocation,
                    contentDescription = "Pusatkan ke Kendaraan",
                    isDark = isDark,
                    onClick = { webViewRef?.evaluateJavascript("window.bikoraMap && window.bikoraMap.recenter();", null) }
                )
            }
        }

        // Top-left live vehicle badge (only in full interactive map or when offline in mini-map)
        if (interactive || tileErrorSeen) {
            Surface(
                color = if (isDark) Color(0xCC0D1623) else Color(0xE6FFFFFF),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = if (tileErrorSeen) {
                        "Offline"
                    } else {
                        "Peta Parkir • ±${accuracyMeters.toInt().coerceAtLeast(1)}m"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (tileErrorSeen) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun MapOverlayTextButton(
    symbol: String,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (isDark) Color(0xD9101B2B) else Color(0xEBFFFFFF),
        shadowElevation = 3.dp,
        modifier = Modifier.size(32.dp)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun MapOverlayControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (isDark) Color(0xD9101B2B) else Color(0xEBFFFFFF),
        shadowElevation = 3.dp,
        modifier = Modifier.size(32.dp)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

private fun buildParkingMapHtml(
    lat: Double,
    lon: Double,
    accuracyM: Float,
    label: String,
    isDark: Boolean,
    initialZoom: Int = 16
): String {
    val latStr = String.format(Locale.US, "%.7f", lat)
    val lonStr = String.format(Locale.US, "%.7f", lon)
    val accStr = String.format(Locale.US, "%.1f", accuracyM)
    val tileFilter = if (isDark) {
        "filter: invert(92%) hue-rotate(180deg) brightness(95%) contrast(92%);"
    } else {
        ""
    }
    val bgHex = if (isDark) "#0E1622" else "#E7EEF5"
    val pinBg = if (isDark) "#22D3EE" else "#0284C7"
    val labelBg = if (isDark) "rgba(12,20,33,0.9)" else "rgba(255,255,255,0.94)"
    val labelFg = if (isDark) "#F1F5F9" else "#0F172A"

    return """
<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no">
<style>
  html,body,#map{margin:0;padding:0;width:100%;height:100%;overflow:hidden;background:$bgHex;touch-action:none;user-select:none;font-family:sans-serif;}
  #map{position:fixed;inset:0;}
  #tiles{position:absolute;inset:0;overflow:hidden;$tileFilter}
  .tile{position:absolute;width:256px;height:256px;image-rendering:auto;pointer-events:none;}
  #overlay{position:absolute;inset:0;pointer-events:none;}
  #acc{position:absolute;left:50%;top:50%;border-radius:50%;background:rgba(34,211,238,0.18);border:1.5px solid rgba(34,211,238,0.65);transform:translate(-50%,-50%);}
  #pinWrap{position:absolute;left:50%;top:50%;transform:translate(-50%,-50%);display:flex;flex-direction:column;align-items:center;}
  #pinLabel{position:absolute;bottom:15px;background:$labelBg;color:$labelFg;font-size:10px;font-weight:700;padding:1.5px 6px;border-radius:7px;box-shadow:0 2px 6px rgba(0,0,0,0.28);white-space:nowrap;}
  #pinDot{width:14px;height:14px;border-radius:50%;background:$pinBg;border:2.5px solid #fff;box-shadow:0 0 0 3px rgba(34,211,238,0.35),0 2px 6px rgba(0,0,0,0.45);}
</style>
</head>
<body>
<div id="map">
  <div id="tiles"></div>
  <div id="overlay">
    <div id="acc"></div>
    <div id="pinWrap">
      <div id="pinLabel">$label</div>
      <div id="pinDot"></div>
    </div>
  </div>
</div>
<script>
(function(){
  const targetLat = $latStr, targetLon = $lonStr, accMeters = $accStr;
  let centerLat = targetLat, centerLon = targetLon, zoom = $initialZoom;
  const mapEl = document.getElementById('map');
  const tilesEl = document.getElementById('tiles');
  const accEl = document.getElementById('acc');
  const pinEl = document.getElementById('pinWrap');
  const tileCache = new Map();

  function latLonToWorld(lat, lon, z) {
    const scale = 256 * Math.pow(2, z);
    const x = (lon + 180) / 360 * scale;
    const rad = lat * Math.PI / 180;
    const y = (1 - Math.log(Math.tan(rad) + 1 / Math.cos(rad)) / Math.PI) / 2 * scale;
    return {x, y};
  }
  function worldToLatLon(x, y, z) {
    const scale = 256 * Math.pow(2, z);
    const lon = x / scale * 360 - 180;
    const n = Math.PI - 2 * Math.PI * y / scale;
    const lat = 180 / Math.PI * Math.atan(0.5 * (Math.exp(n) - Math.exp(-n)));
    return {lat, lon};
  }

  function render() {
    const rect = mapEl.getBoundingClientRect();
    const w = Math.round(rect.width) || window.innerWidth || 200;
    const h = Math.round(rect.height) || window.innerHeight || 100;
    const c = latLonToWorld(centerLat, centerLon, zoom);
    const left = c.x - w / 2, top = c.y - h / 2;
    const minTx = Math.floor(left / 256), maxTx = Math.floor((left + w) / 256);
    const minTy = Math.floor(top / 256), maxTy = Math.floor((top + h) / 256);
    const maxN = Math.pow(2, zoom);
    const needed = new Set();

    for (let tx = minTx; tx <= maxTx; tx++) {
      for (let ty = minTy; ty <= maxTy; ty++) {
        if (ty < 0 || ty >= maxN) continue;
        const wrappedX = ((tx % maxN) + maxN) % maxN;
        const key = zoom + '/' + tx + '/' + ty;
        needed.add(key);
        let img = tileCache.get(key);
        if (!img) {
          img = document.createElement('img');
          img.className = 'tile';
          img.referrerPolicy = 'no-referrer';
          img.src = 'https://tile.openstreetmap.org/' + zoom + '/' + wrappedX + '/' + ty + '.png';
          tileCache.set(key, img);
          tilesEl.appendChild(img);
        }
        img.style.left = Math.round(tx * 256 - left) + 'px';
        img.style.top = Math.round(ty * 256 - top) + 'px';
      }
    }
    for (const [key, img] of tileCache.entries()) {
      if (!needed.has(key)) {
        img.remove();
        tileCache.delete(key);
      }
    }

    const p = latLonToWorld(targetLat, targetLon, zoom);
    const px = p.x - left, py = p.y - top;
    pinEl.style.left = px + 'px';
    pinEl.style.top = py + 'px';

    const metersPerPx = 156543.03392 * Math.cos(targetLat * Math.PI / 180) / Math.pow(2, zoom);
    const radiusPx = Math.max(12, Math.min(90, accMeters / metersPerPx));
    accEl.style.left = px + 'px';
    accEl.style.top = py + 'px';
    accEl.style.width = (radiusPx * 2) + 'px';
    accEl.style.height = (radiusPx * 2) + 'px';
  }

  let dragging = false, lastX = 0, lastY = 0;
  mapEl.addEventListener('pointerdown', (e) => {
    dragging = true; lastX = e.clientX; lastY = e.clientY;
    mapEl.setPointerCapture && mapEl.setPointerCapture(e.pointerId);
  });
  mapEl.addEventListener('pointermove', (e) => {
    if (!dragging) return;
    const dx = e.clientX - lastX, dy = e.clientY - lastY;
    lastX = e.clientX; lastY = e.clientY;
    const c = latLonToWorld(centerLat, centerLon, zoom);
    const next = worldToLatLon(c.x - dx, c.y - dy, zoom);
    centerLat = Math.max(-85, Math.min(85, next.lat));
    centerLon = next.lon;
    render();
  });
  mapEl.addEventListener('pointerup', () => { dragging = false; });
  mapEl.addEventListener('pointercancel', () => { dragging = false; });

  window.bikoraMap = {
    zoomIn: () => { if (zoom < 19) { zoom++; render(); } },
    zoomOut: () => { if (zoom > 13) { zoom--; render(); } },
    recenter: () => { centerLat = targetLat; centerLon = targetLon; zoom = $initialZoom; render(); }
  };

  window.addEventListener('resize', render);
  if (typeof ResizeObserver !== 'undefined') {
    new ResizeObserver(render).observe(mapEl);
  }
  render();
  requestAnimationFrame(render);
  setTimeout(render, 120);
  setTimeout(render, 350);
})();
</script>
</body>
</html>
""".trimIndent()
}
