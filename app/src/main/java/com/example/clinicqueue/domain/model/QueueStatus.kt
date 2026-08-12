package com.example.clinicqueue.domain.model

import com.example.clinicqueue.R

enum class QueueStatus(val labelRes: Int) {
    WAITING(R.string.status_waiting),
    IN_PROGRESS(R.string.status_in_progress),
    COMPLETED(R.string.status_completed),
    NO_SHOW(R.string.status_no_show)
}
