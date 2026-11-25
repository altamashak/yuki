package com.example

import android.app.Application
import com.example.data.VoiceRoomRepository
import com.example.data.YukiRepository
import com.example.voiceroom.VoiceRoomAudioEngine
import com.example.voiceroom.VoiceRoomSessionManager
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore

class YukiApplication : Application() {
    lateinit var firestore: FirebaseFirestore
        private set
    lateinit var yukiRepository: YukiRepository
        private set
    lateinit var voiceRoomRepository: VoiceRoomRepository
        private set
    lateinit var voiceRoomAudioEngine: VoiceRoomAudioEngine
        private set
    lateinit var voiceRoomSessionManager: VoiceRoomSessionManager
        private set

    override fun onCreate() {
        super.onCreate()
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }
        val databaseId = getString(R.string.firestore_database_id)
        firestore = FirebaseFirestore.getInstance(databaseId)
        yukiRepository = YukiRepository(applicationContext)
        voiceRoomRepository = VoiceRoomRepository(firestore)
        voiceRoomAudioEngine = VoiceRoomAudioEngine(applicationContext, firestore)
        voiceRoomSessionManager = VoiceRoomSessionManager(
            appContext = applicationContext,
            repository = voiceRoomRepository,
            audioEngine = voiceRoomAudioEngine
        )
    }
}
