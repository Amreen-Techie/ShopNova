package com.pkg.shopnova

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.IntentFilter
import android.content.BroadcastReceiver
import android.content.Context
import android.os.Build
import android.widget.Button
import android.widget.TextView
import androidx.annotation.RequiresApi

import com.pkg.service.OrderTrackingService

class OrderDetailsActivity : Activity() {

    private lateinit var tvOrderStatus: TextView

    private val orderReceiver = object : BroadcastReceiver() {

        override fun onReceive(
            context: Context?,
            intent: Intent?
        ) {

            val status = intent?.getStringExtra(
                OrderTrackingService.EXTRA_STATUS
            )

            tvOrderStatus.text = status ?: "Unknown Status"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_order_details)

        tvOrderStatus = findViewById(R.id.tvOrderStatus)

        val btnStart = findViewById<Button>(
            R.id.btnStartTracking
        )

        val btnStop = findViewById<Button>(
            R.id.btnStopTracking
        )

        btnStart.setOnClickListener {

            val intent = Intent(
                this,
                OrderTrackingService::class.java
            )

            startService(intent)

            tvOrderStatus.text = "Tracking Started..."
        }

        btnStop.setOnClickListener {

            val intent = Intent(
                this,
                OrderTrackingService::class.java
            )

            stopService(intent)

            tvOrderStatus.text = "Tracking Stopped"
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onStart() {
        super.onStart()

        val filter = IntentFilter(
            OrderTrackingService.ACTION_ORDER_UPDATE
        )

        registerReceiver(
            orderReceiver,
            filter,
            Context.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(orderReceiver)
    }
}
