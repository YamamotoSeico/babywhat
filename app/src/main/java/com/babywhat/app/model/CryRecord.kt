package com.babywhat.app.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.babywhat.app.analysis.Confidence
import com.babywhat.app.analysis.CryReason

/**
 * 울음 분석 기록. 녹음 원본은 저장하지 않고 특징 벡터만 남긴다.
 * confirmedReason은 부모가 알려 준 실제 이유로, 우리 아기 맞춤 학습에 쓰인다.
 */
@Entity(tableName = "cry_records", indices = [Index(value = ["timestamp"])])
data class CryRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val durationSec: Double,
    val topReason: CryReason,
    val confidence: Confidence,
    /** "HUNGRY=0.5123;TIRED=0.2011;…" */
    val probabilities: String,
    val featureVersion: Int,
    /** 쉼표로 구분한 특징 벡터. */
    val featureVector: String,
    val medianF0: Double?,
    val painAlert: Boolean,
    val confirmedReason: CryReason? = null,
)
