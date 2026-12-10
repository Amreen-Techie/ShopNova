package com.pkg.service

import android.app.Service
import android.app.Service.START_NOT_STICKY
import android.bluetooth.BluetoothClass
import android.content.Intent
import android.os.IBinder
import android.util.Log


class OrderTrackingService : Service() {

    companion object {
        const val ACTION_ORDER_UPDATE =
            "com.pkg.ORDER_UPDATE"

        const val EXTRA_STATUS = "order_status"
    }

    @Volatile
    private var isRunning = false

    private var trackingThread: Thread? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        if (isRunning) return START_NOT_STICKY

        isRunning = true

        trackingThread = Thread {

            val orderStatuses = listOf(
                "Order Confirmed",
                "Order Packed",
                "Order Shipped",
                "Out for Delivery",
                "Order Delivered"
            )

            for (status in orderStatuses) {

                if (!isRunning) break

                Log.d("OrderService", status)

                val updateIntent =
                    Intent(ACTION_ORDER_UPDATE).apply {
                        setPackage(packageName)
                        putExtra(EXTRA_STATUS, status)
                    }

                sendBroadcast(updateIntent)

                try {
                    Thread.sleep(5000)
                } catch (e: InterruptedException) {
                    break
                }
            }

            stopSelf()

        }.also {
            it.start()
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        isRunning = false
        trackingThread?.interrupt()
        trackingThread = null

        Log.d("OrderService", "Service Stopped")

        super.onDestroy()
    }
}
