package pe.edu.rutautp.android.domain.notifications

data class TravelNotice(val id: String, val title: String, val message: String)

/** Notification boundary for future FCM and local notification adapters. */
interface TravelNotificationPublisher {
    suspend fun publish(notice: TravelNotice)
}
