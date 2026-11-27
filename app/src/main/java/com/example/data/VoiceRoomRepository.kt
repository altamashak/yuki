package com.example.data

import android.content.Context
import com.example.R
import com.example.model.*
import com.example.util.PasswordHasher
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom

class VoiceRoomRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val random = SecureRandom()

    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Please sign in with Google to use Voice Rooms.")

    // -------------------------------------------------------------------------
    // Discovery & Profile Streams (No unauthenticated queries, no composite index needed)
    // -------------------------------------------------------------------------

    fun observePublicRooms(category: RoomCategory? = null): Flow<List<VoiceRoom>> = flow {
        requireUid()
        val baseQuery = db.collection("voice_rooms")
            .whereEqualTo("visibility", RoomVisibility.PUBLIC.wireValue)
        val query = if (category != null) {
            baseQuery.whereEqualTo("category", category.wireValue)
        } else {
            baseQuery
        }
        emitAll(
            query
                .snapshots()
                .map { snapshot ->
                    snapshot.documents
                        .mapNotNull { VoiceRoom.fromSnapshot(it) }
                        .filter { it.status == "ACTIVE" }
                        .sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
        )
    }

    fun observeOwnedRooms(uid: String): Flow<List<VoiceRoom>> {
        if (uid.isBlank() || auth.currentUser?.uid != uid) return emptyFlow()
        return db.collection("voice_rooms")
            .whereEqualTo("ownerId", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.documents
                    .mapNotNull { VoiceRoom.fromSnapshot(it) }
                    .filter { it.status == "ACTIVE" }
            }
    }

    fun observeVoiceHistoryRoomIds(uid: String): Flow<List<String>> {
        if (uid.isBlank() || auth.currentUser?.uid != uid) return emptyFlow()
        return db.collection("users").document(uid).collection("voice_history")
            .snapshots()
            .map { snapshot ->
                snapshot.documents
                    .sortedByDescending {
                        it.getTimestamp("visitedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: Timestamp(0, 0)
                    }
                    .map { it.id }
            }
    }

    fun observeFollowingUids(uid: String): Flow<Set<String>> {
        if (uid.isBlank()) return emptyFlow()
        return db.collection("users").document(uid).collection("following")
            .snapshots()
            .map { snapshot -> snapshot.documents.map { it.id }.toSet() }
    }

    // -------------------------------------------------------------------------
    // In-Room Live Streams
    // -------------------------------------------------------------------------

    fun observeRoom(roomId: String): Flow<VoiceRoom?> = flow {
        requireUid()
        if (roomId.isBlank()) {
            emit(null)
            return@flow
        }
        emitAll(
            db.collection("voice_rooms").document(roomId)
                .snapshots()
                .map { VoiceRoom.fromSnapshot(it) }
        )
    }

    fun observeSeats(roomId: String): Flow<List<VoiceRoomSeat>> = flow {
        requireUid()
        emitAll(
            db.collection("voice_rooms").document(roomId).collection("seats")
                .snapshots()
                .map { snap ->
                    val byIndex = snap.documents.mapNotNull { VoiceRoomSeat.fromSnapshot(it) }
                        .associateBy { it.seatIndex }
                    (0..7).map { idx -> byIndex[idx] ?: VoiceRoomSeat(id = idx.toString(), seatIndex = idx) }
                }
        )
    }

    fun observeMembers(roomId: String): Flow<List<VoiceRoomMember>> = flow {
        requireUid()
        emitAll(
            db.collection("voice_rooms").document(roomId).collection("members")
                .snapshots()
                .map { snap ->
                    val now = System.currentTimeMillis()
                    snap.documents
                        .mapNotNull { VoiceRoomMember.fromSnapshot(it) }
                        .filter { it.isRecentlyActive(nowMillis = now) }
                        .sortedWith(
                            compareBy<VoiceRoomMember> {
                                when (it.roleEnum()) {
                                    RoomRole.OWNER -> 0
                                    RoomRole.ADMIN -> 1
                                    RoomRole.MEMBER -> 2
                                    RoomRole.LISTENER -> 3
                                }
                            }.thenBy { it.name.lowercase() }
                        )
                }
        )
    }

    fun observeMessages(roomId: String): Flow<List<VoiceRoomMessage>> = flow {
        requireUid()
        emitAll(
            db.collection("voice_rooms").document(roomId).collection("messages")
                .snapshots()
                .map { snap ->
                    snap.documents
                        .mapNotNull { VoiceRoomMessage.fromSnapshot(it) }
                        .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                        .takeLast(200)
                }
        )
    }

    fun observeMyBan(roomId: String, uid: String): Flow<Boolean> = flow {
        requireUid()
        if (roomId.isBlank() || uid.isBlank()) {
            emit(false)
            return@flow
        }
        emitAll(
            db.collection("voice_rooms").document(roomId).collection("bans").document(uid)
                .snapshots()
                .map { it.exists() }
        )
    }

    // -------------------------------------------------------------------------
    // Room Lookup & Password Verification
    // -------------------------------------------------------------------------

    suspend fun lookupRoomByIdOrCode(input: String): Result<VoiceRoom?> {
        val clean = input.trim().removePrefix("room_")
        val docId = "room_$clean"
        return try {
            requireUid()
            val direct = db.collection("voice_rooms").document(docId).get().await()
            val parsedDirect = VoiceRoom.fromSnapshot(direct)
            if (parsedDirect != null && parsedDirect.status == "ACTIVE") {
                return Result.success(parsedDirect)
            }
            val exact = db.collection("voice_rooms").document(input.trim()).get().await()
            val parsedExact = VoiceRoom.fromSnapshot(exact)
            if (parsedExact != null && parsedExact.status == "ACTIVE") {
                return Result.success(parsedExact)
            }
            Result.success(null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.GET, "voice_rooms/$docId")
            Result.failure(e)
        }
    }

    suspend fun verifyRoomPassword(roomId: String, rawPassword: String): Result<String> {
        val path = "voice_rooms/$roomId/secrets/lock"
        return try {
            requireUid()
            val lockSnap = db.collection("voice_rooms").document(roomId)
                .collection("secrets").document("lock").get().await()
            if (!lockSnap.exists()) {
                return Result.failure(IllegalStateException("Room lock configuration not found."))
            }
            val storedHash = lockSnap.getString("passwordHash") ?: ""
            val candidateHash = PasswordHasher.sha256Hex(rawPassword, roomId)
            if (storedHash.isNotBlank() && storedHash == candidateHash) {
                Result.success(candidateHash)
            } else {
                Result.failure(IllegalArgumentException("Incorrect room password."))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    // -------------------------------------------------------------------------
    // Create Room (Server-enforced limit <= 3 active rooms per owner)
    // -------------------------------------------------------------------------

    suspend fun createVoiceRoom(
        owner: User,
        title: String,
        description: String,
        category: RoomCategory,
        coverUrl: String,
        visibility: RoomVisibility,
        rawPassword: String?,
        seatPermission: SeatPermission,
        announcement: String = "",
        roomMode: RoomMode = RoomMode.NORMAL
    ): Result<VoiceRoom> {
        val cleanTitle = title.trim()
        if (cleanTitle.length !in 2..60) {
            return Result.failure(IllegalArgumentException("Room name must be between 2 and 60 characters."))
        }
        val cleanPassword = rawPassword?.trim().orEmpty()
        if (cleanPassword.isNotEmpty() && cleanPassword.length < 4) {
            return Result.failure(IllegalArgumentException("Room password must be at least 4 characters."))
        }

        var path = "voice_rooms"
        return try {
            val uid = requireUid()
            // Enforce per-owner active room limit (max 3 active rooms)
            val existingOwned = db.collection("voice_rooms")
                .whereEqualTo("ownerId", uid)
                .get()
                .await()
            val activeOwnedCount = existingOwned.documents
                .mapNotNull { VoiceRoom.fromSnapshot(it) }
                .count { it.status == "ACTIVE" }
            if (activeOwnedCount >= MAX_ACTIVE_ROOMS_PER_OWNER) {
                return Result.failure(
                    IllegalStateException("You already own $MAX_ACTIVE_ROOMS_PER_OWNER active Voice Rooms. Close an existing room before creating another.")
                )
            }

            // Generate collision-free 6-digit public room ID
            var publicId: String
            var roomId: String
            var attempts = 0
            do {
                publicId = (100_000 + random.nextInt(900_000)).toString()
                roomId = "room_$publicId"
                val checkSnap = db.collection("voice_rooms").document(roomId).get().await()
                attempts++
            } while (checkSnap.exists() && attempts < 6)

            path = "voice_rooms/$roomId"
            val hasPassword = cleanPassword.isNotEmpty()
            val roomRef = db.collection("voice_rooms").document(roomId)

            val roomPayload = mapOf(
                "publicRoomId" to publicId,
                "ownerId" to uid,
                "ownerName" to owner.name.take(60).ifBlank { "Host" },
                "ownerAvatar" to owner.avatarUrl.take(800),
                "title" to cleanTitle,
                "description" to description.trim().take(300),
                "coverUrl" to coverUrl.trim().take(800),
                "category" to category.wireValue,
                "roomMode" to roomMode.wireValue,
                "roomTag" to category.wireValue,
                "backgroundId" to RoomBackground.BRIEF.wireValue,
                "visibility" to visibility.wireValue,
                "hasPassword" to hasPassword,
                "seatPermission" to seatPermission.wireValue,
                "partnerSeatMode" to "DISABLED",
                "announcement" to announcement.trim().take(500).ifBlank {
                    "Welcome to $cleanTitle. Respect everyone on mic and enjoy calm conversation on 雪 YUKI."
                },
                "banTextChat" to false,
                "banPhotoChat" to false,
                "banRedPacket" to false,
                "manageEventEnabled" to true,
                "membershipFee" to 30,
                "status" to "ACTIVE",
                "onlineCount" to 1,
                "adminUids" to emptyList<String>(),
                "invitedSeatUids" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            // Commit room doc FIRST so subcollection security rules `get(voice_rooms/{roomId})` succeed!
            roomRef.set(roomPayload).await()

            val batch = db.batch()
            val initialSeats = VoiceRoomSeat.initialSeatsForOwner(
                ownerId = uid,
                ownerName = owner.name,
                ownerAvatar = owner.avatarUrl
            )
            initialSeats.forEach { seat ->
                val seatRef = roomRef.collection("seats").document(seat.seatIndex.toString())
                batch.set(
                    seatRef,
                    mapOf(
                        "seatIndex" to seat.seatIndex,
                        "occupantId" to seat.occupantId,
                        "occupantName" to seat.occupantName,
                        "occupantAvatar" to seat.occupantAvatar,
                        "locked" to seat.locked,
                        "micEnabled" to seat.micEnabled,
                        "mutedByAdmin" to seat.mutedByAdmin,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (hasPassword) {
                val hash = PasswordHasher.sha256Hex(cleanPassword, roomId)
                batch.set(
                    roomRef.collection("secrets").document("lock"),
                    mapOf(
                        "passwordHash" to hash,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.set(
                roomRef.collection("members").document(uid),
                mapOf(
                    "userId" to uid,
                    "name" to owner.name.take(60).ifBlank { "Host" },
                    "avatarUrl" to owner.avatarUrl.take(800),
                    "role" to RoomRole.OWNER.wireValue,
                    "active" to true,
                    "mutedByAdmin" to false,
                    "passwordProof" to "",
                    "joinedAt" to FieldValue.serverTimestamp(),
                    "lastSeenAt" to FieldValue.serverTimestamp()
                )
            )

            batch.set(
                roomRef.collection("messages").document("msg_welcome"),
                mapOf(
                    "roomId" to roomId,
                    "senderId" to uid,
                    "senderName" to "YUKI System",
                    "senderAvatar" to "",
                    "type" to RoomMessageType.SYSTEM.wireValue,
                    "body" to "Room created. Be kind, avoid spam, and enjoy respectful live voice chat.",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            batch.set(
                db.collection("users").document(uid).collection("voice_history").document(roomId),
                mapOf(
                    "roomId" to roomId,
                    "visitedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()

            val createdSnap = roomRef.get().await()
            val createdRoom = VoiceRoom.fromSnapshot(createdSnap) ?: VoiceRoom(
                id = roomId,
                publicRoomId = publicId,
                ownerId = uid,
                ownerName = owner.name,
                ownerAvatar = owner.avatarUrl,
                title = cleanTitle,
                description = description.trim(),
                coverUrl = coverUrl.trim(),
                category = category.wireValue,
                roomTag = category.wireValue,
                visibility = visibility.wireValue,
                hasPassword = hasPassword,
                seatPermission = seatPermission.wireValue,
                onlineCount = 1
            )
            Result.success(createdRoom)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // -------------------------------------------------------------------------
    // Join, Presence Heartbeat, Leave
    // -------------------------------------------------------------------------

    suspend fun joinRoom(
        roomId: String,
        user: User,
        passwordProof: String = ""
    ): Result<VoiceRoom> {
        val roomRef = db.collection("voice_rooms").document(roomId)
        return try {
            val uid = requireUid()
            val banSnap = roomRef.collection("bans").document(uid).get().await()
            if (banSnap.exists()) {
                return Result.failure(IllegalStateException("You are banned from this Voice Room."))
            }

            val roomSnap = roomRef.get().await()
            val room = VoiceRoom.fromSnapshot(roomSnap)
                ?: return Result.failure(IllegalStateException("Voice Room no longer exists."))
            if (room.status != "ACTIVE") {
                return Result.failure(IllegalStateException("This Voice Room has been closed by the host."))
            }

            val role = when {
                room.ownerId == uid -> RoomRole.OWNER.wireValue
                uid in room.adminUids -> RoomRole.ADMIN.wireValue
                else -> RoomRole.MEMBER.wireValue
            }

            val memberRef = roomRef.collection("members").document(uid)
            val existingMember = memberRef.get().await()
            if (existingMember.exists()) {
                memberRef.update(
                    mapOf(
                        "name" to user.name.take(60).ifBlank { "Member" },
                        "avatarUrl" to user.avatarUrl.take(800),
                        "active" to true,
                        "lastSeenAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                memberRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to user.name.take(60).ifBlank { "Member" },
                        "avatarUrl" to user.avatarUrl.take(800),
                        "role" to role,
                        "active" to true,
                        "mutedByAdmin" to false,
                        "passwordProof" to passwordProof,
                        "joinedAt" to FieldValue.serverTimestamp(),
                        "lastSeenAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            db.collection("users").document(uid)
                .collection("voice_history").document(roomId)
                .set(
                    mapOf(
                        "roomId" to roomId,
                        "visitedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

            postSystemMessageInternal(roomId, uid, "${user.name.ifBlank { "Member" }} entered the room")
            Result.success(room)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.WRITE, "voice_rooms/$roomId/members")
            Result.failure(e)
        }
    }

    suspend fun sendHeartbeat(roomId: String, liveMemberCount: Int): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            val roomRef = db.collection("voice_rooms").document(roomId)
            roomRef.collection("members").document(uid).update(
                mapOf(
                    "active" to true,
                    "lastSeenAt" to FieldValue.serverTimestamp()
                )
            ).await()
            roomRef.update(
                mapOf(
                    "onlineCount" to liveMemberCount.coerceIn(0, 5000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.UPDATE, "voice_rooms/$roomId/members")
            Result.failure(e)
        }
    }

    suspend fun leaveRoom(
        roomId: String,
        userName: String,
        seatIndex: Int?,
        remainingCount: Int
    ): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            val roomRef = db.collection("voice_rooms").document(roomId)

            if (seatIndex != null && seatIndex in 0..7) {
                runCatching { releaseSeat(roomId, seatIndex) }
            }

            runCatching {
                postSystemMessageInternal(roomId, uid, "${userName.ifBlank { "Member" }} left the room")
            }

            runCatching {
                roomRef.collection("members").document(uid).delete().await()
            }

            runCatching {
                roomRef.update(
                    mapOf(
                        "onlineCount" to (remainingCount - 1).coerceAtLeast(0),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.DELETE, "voice_rooms/$roomId/members")
            Result.failure(e)
        }
    }

    // -------------------------------------------------------------------------
    // Atomic Seat Operations
    // -------------------------------------------------------------------------

    suspend fun claimSeat(
        roomId: String,
        seatIndex: Int,
        user: User,
        previousSeatIndex: Int?,
        micEnabled: Boolean
    ): Result<Unit> {
        if (seatIndex !in 0..7) {
            return Result.failure(IllegalArgumentException("Invalid seat index."))
        }
        val roomRef = db.collection("voice_rooms").document(roomId)
        val seatRef = roomRef.collection("seats").document(seatIndex.toString())

        return try {
            val uid = requireUid()
            val seatRefs = (0..7).map { roomRef.collection("seats").document(it.toString()) }
            db.runTransaction { tx ->
                val roomSnap = tx.get(roomRef)
                val room = VoiceRoom.fromSnapshot(roomSnap)
                    ?: throw IllegalStateException("Room not found.")
                if (room.status != "ACTIVE") {
                    throw IllegalStateException("This room has ended.")
                }

                // Read all 8 seat documents upfront before performing any transaction writes.
                val allSeats = seatRefs.mapIndexed { idx, ref ->
                    VoiceRoomSeat.fromSnapshot(tx.get(ref)) ?: VoiceRoomSeat(id = idx.toString(), seatIndex = idx)
                }
                val seat = allSeats.getOrNull(seatIndex)
                    ?: throw IllegalStateException("Seat not initialized.")

                if (seat.locked) {
                    throw IllegalStateException("Seat #${seatIndex + 1} is locked by the host.")
                }
                if (seat.occupantId.isNotBlank() && seat.occupantId != uid) {
                    throw IllegalStateException("Seat #${seatIndex + 1} was just claimed by ${seat.occupantName.ifBlank { "another speaker" }}.")
                }

                val isAllowedByPerm = room.seatPermissionEnum() == SeatPermission.ANYONE ||
                    room.isAdmin(uid) ||
                    uid in room.invitedSeatUids
                if (!isAllowedByPerm) {
                    throw IllegalStateException("This room requires host approval or an invitation to take a seat.")
                }

                val seatsToVacate = (VoiceRoomSeat.vacatedSeatIndicesForUser(allSeats, uid, seatIndex) +
                    listOfNotNull(previousSeatIndex?.takeIf { it in 0..7 && it != seatIndex && allSeats[it].occupantId == uid }))
                    .distinct()

                seatsToVacate.forEach { vacateIdx ->
                    tx.update(
                        seatRefs[vacateIdx],
                        mapOf(
                            "occupantId" to "",
                            "occupantName" to "",
                            "occupantAvatar" to "",
                            "micEnabled" to false,
                            "mutedByAdmin" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                tx.update(
                    seatRef,
                    mapOf(
                        "occupantId" to uid,
                        "occupantName" to user.name.take(60).ifBlank { "Speaker" },
                        "occupantAvatar" to user.avatarUrl.take(800),
                        "micEnabled" to micEnabled,
                        "mutedByAdmin" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.UPDATE, seatRef.path)
            Result.failure(e)
        }
    }

    suspend fun releaseSeat(roomId: String, seatIndex: Int): Result<Unit> {
        val seatRef = db.collection("voice_rooms").document(roomId)
            .collection("seats").document(seatIndex.toString())
        return try {
            requireUid()
            seatRef.update(
                mapOf(
                    "occupantId" to "",
                    "occupantName" to "",
                    "occupantAvatar" to "",
                    "micEnabled" to false,
                    "mutedByAdmin" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.UPDATE, seatRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleSelfMic(roomId: String, seatIndex: Int, micEnabled: Boolean): Result<Unit> {
        val seatRef = db.collection("voice_rooms").document(roomId)
            .collection("seats").document(seatIndex.toString())
        return try {
            requireUid()
            seatRef.update(
                mapOf(
                    "micEnabled" to micEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.UPDATE, seatRef.path)
            Result.failure(e)
        }
    }

    // -------------------------------------------------------------------------
    // Owner & Admin Seat/User Controls
    // -------------------------------------------------------------------------

    suspend fun adminLockSeat(roomId: String, seatIndex: Int, locked: Boolean): Result<Unit> {
        val seatRef = db.collection("voice_rooms").document(roomId)
            .collection("seats").document(seatIndex.toString())
        return try {
            val uid = requireUid()
            val updates = mutableMapOf<String, Any>(
                "locked" to locked,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (locked) {
                updates["occupantId"] = ""
                updates["occupantName"] = ""
                updates["occupantAvatar"] = ""
                updates["micEnabled"] = false
                updates["mutedByAdmin"] = false
            }
            seatRef.update(updates).await()
            postSystemMessageInternal(
                roomId,
                uid,
                if (locked) "Seat #${seatIndex + 1} locked by host" else "Seat #${seatIndex + 1} unlocked by host"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.UPDATE, seatRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminMuteSeat(roomId: String, seatIndex: Int, muted: Boolean, targetName: String): Result<Unit> {
        val seatRef = db.collection("voice_rooms").document(roomId)
            .collection("seats").document(seatIndex.toString())
        return try {
            val uid = requireUid()
            val updates = mutableMapOf<String, Any>(
                "mutedByAdmin" to muted,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (muted) {
                updates["micEnabled"] = false
            }
            seatRef.update(updates).await()
            postSystemMessageInternal(
                roomId,
                uid,
                if (muted) "$targetName was muted by host" else "$targetName was unmuted by host"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.UPDATE, seatRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminRemoveFromSeat(roomId: String, seatIndex: Int, targetName: String): Result<Unit> {
        val seatRef = db.collection("voice_rooms").document(roomId)
            .collection("seats").document(seatIndex.toString())
        return try {
            val uid = requireUid()
            seatRef.update(
                mapOf(
                    "occupantId" to "",
                    "occupantName" to "",
                    "occupantAvatar" to "",
                    "micEnabled" to false,
                    "mutedByAdmin" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            postSystemMessageInternal(roomId, uid, "$targetName was moved to listener")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.UPDATE, seatRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminInviteUserToSeat(roomId: String, targetUid: String, targetName: String): Result<Unit> {
        val roomRef = db.collection("voice_rooms").document(roomId)
        return try {
            val uid = requireUid()
            roomRef.update(
                mapOf(
                    "invitedSeatUids" to FieldValue.arrayUnion(targetUid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            postSystemMessageInternal(roomId, uid, "Host invited $targetName to take a speaker seat")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.UPDATE, roomRef.path)
            Result.failure(e)
        }
    }

    suspend fun adminKickAndBanUser(
        roomId: String,
        targetUid: String,
        targetName: String,
        reason: String,
        seatIndex: Int?
    ): Result<Unit> {
        val roomRef = db.collection("voice_rooms").document(roomId)
        return try {
            val uid = requireUid()
            roomRef.collection("bans").document(targetUid).set(
                mapOf(
                    "targetUid" to targetUid,
                    "targetName" to targetName.take(60),
                    "bannedBy" to uid,
                    "reason" to reason.take(240).ifBlank { "Removed by room admin" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            if (seatIndex != null && seatIndex in 0..7) {
                roomRef.collection("seats").document(seatIndex.toString()).update(
                    mapOf(
                        "occupantId" to "",
                        "occupantName" to "",
                        "occupantAvatar" to "",
                        "micEnabled" to false,
                        "mutedByAdmin" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            runCatching {
                roomRef.collection("members").document(targetUid).delete().await()
            }

            postSystemMessageInternal(roomId, uid, "$targetName was removed from the room")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.WRITE, "voice_rooms/$roomId/bans/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun toggleAdminRole(roomId: String, targetUid: String, makeAdmin: Boolean): Result<Unit> {
        val roomRef = db.collection("voice_rooms").document(roomId)
        return try {
            requireUid()
            roomRef.update(
                mapOf(
                    "adminUids" to if (makeAdmin) FieldValue.arrayUnion(targetUid) else FieldValue.arrayRemove(targetUid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            roomRef.collection("members").document(targetUid).update(
                mapOf(
                    "role" to if (makeAdmin) RoomRole.ADMIN.wireValue else RoomRole.MEMBER.wireValue,
                    "lastSeenAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.UPDATE, roomRef.path)
            Result.failure(e)
        }
    }

    // -------------------------------------------------------------------------
    // Room Settings & Background Updates
    // -------------------------------------------------------------------------

    suspend fun updateRoomSettings(
        roomId: String,
        title: String? = null,
        announcement: String? = null,
        postAnnouncementAsMessage: Boolean = false,
        roomMode: RoomMode? = null,
        categoryTag: RoomCategory? = null,
        background: RoomBackground? = null,
        banTextChat: Boolean? = null,
        banPhotoChat: Boolean? = null,
        seatPermission: SeatPermission? = null,
        banRedPacket: Boolean? = null,
        manageEventEnabled: Boolean? = null,
        membershipFee: Int? = null,
        partnerSeatMode: String? = null,
        coverUrl: String? = null
    ): Result<Unit> {
        val roomRef = db.collection("voice_rooms").document(roomId)
        return try {
            val uid = requireUid()
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            title?.trim()?.let {
                require(it.length in 2..60) { "Title must be 2–60 characters." }
                updates["title"] = it
            }
            announcement?.trim()?.let {
                require(it.length <= 500) { "Announcement must be under 500 characters." }
                updates["announcement"] = it
            }
            roomMode?.let { updates["roomMode"] = it.wireValue }
            categoryTag?.let {
                updates["roomTag"] = it.wireValue
                updates["category"] = it.wireValue
            }
            background?.let { updates["backgroundId"] = it.wireValue }
            banTextChat?.let { updates["banTextChat"] = it }
            banPhotoChat?.let { updates["banPhotoChat"] = it }
            seatPermission?.let { updates["seatPermission"] = it.wireValue }
            banRedPacket?.let { updates["banRedPacket"] = it }
            manageEventEnabled?.let { updates["manageEventEnabled"] = it }
            membershipFee?.let { updates["membershipFee"] = it.coerceAtLeast(0) }
            partnerSeatMode?.let { updates["partnerSeatMode"] = it }
            coverUrl?.trim()?.let { updates["coverUrl"] = it.take(800) }

            roomRef.update(updates).await()

            if (background != null) {
                postSystemMessageInternal(roomId, uid, "Owner changed the background")
            }
            if (postAnnouncementAsMessage && !announcement.isNullOrBlank()) {
                postSystemMessageInternal(roomId, uid, "Announcement: ${announcement.trim()}")
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.UPDATE, roomRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateRoomPassword(roomId: String, enabled: Boolean, rawPassword: String?): Result<Unit> {
        val roomRef = db.collection("voice_rooms").document(roomId)
        val secretRef = roomRef.collection("secrets").document("lock")
        return try {
            requireUid()
            if (enabled) {
                val clean = rawPassword?.trim().orEmpty()
                require(clean.length >= 4) { "Password must be at least 4 characters." }
                val hash = PasswordHasher.sha256Hex(clean, roomId)
                secretRef.set(
                    mapOf(
                        "passwordHash" to hash,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                roomRef.update(
                    mapOf(
                        "hasPassword" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                roomRef.update(
                    mapOf(
                        "hasPassword" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                runCatching { secretRef.delete().await() }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.UPDATE, secretRef.path)
            Result.failure(e)
        }
    }

    suspend fun closeRoom(roomId: String): Result<Unit> {
        val roomRef = db.collection("voice_rooms").document(roomId)
        return try {
            val uid = requireUid()
            postSystemMessageInternal(roomId, uid, "Host closed the Voice Room")
            roomRef.update(
                mapOf(
                    "status" to "CLOSED",
                    "onlineCount" to 0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.UPDATE, roomRef.path)
            Result.failure(e)
        }
    }

    // -------------------------------------------------------------------------
    // Messages & Reports
    // -------------------------------------------------------------------------

    suspend fun sendRoomMessage(
        roomId: String,
        sender: User,
        type: RoomMessageType,
        body: String,
        mediaUrl: String? = null,
        giftName: String? = null,
        giftValue: Int? = null
    ): Result<Unit> {
        val cleanBody = body.trim().take(500)
        if (cleanBody.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty."))
        val msgRef = db.collection("voice_rooms").document(roomId).collection("messages").document()
        return try {
            val uid = requireUid()
            val payload = mutableMapOf<String, Any>(
                "roomId" to roomId,
                "senderId" to uid,
                "senderName" to sender.name.take(60).ifBlank { "Member" },
                "senderAvatar" to sender.avatarUrl.take(800),
                "type" to type.wireValue,
                "body" to cleanBody,
                "createdAt" to FieldValue.serverTimestamp()
            )
            mediaUrl?.takeIf { it.isNotBlank() }?.let { payload["mediaUrl"] = it.take(800) }
            giftName?.takeIf { it.isNotBlank() }?.let { payload["giftName"] = it.take(60) }
            giftValue?.let { payload["giftValue"] = it.coerceAtLeast(0) }

            msgRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun reportRoomOrUser(
        roomId: String,
        targetId: String,
        reason: String,
        details: String
    ): Result<Unit> {
        val reportRef = db.collection("voice_room_reports").document()
        return try {
            val uid = requireUid()
            reportRef.set(
                mapOf(
                    "roomId" to roomId,
                    "reporterId" to uid,
                    "targetId" to targetId.take(128),
                    "reason" to reason.trim().take(120).ifBlank { "Inappropriate conduct" },
                    "details" to details.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.CREATE, reportRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateAdminPermissions(
        roomId: String,
        targetUid: String,
        permissions: Set<AdminPermission>
    ): Result<Unit> {
        val roomRef = db.collection("voice_rooms").document(roomId)
        return try {
            requireUid()
            roomRef.update(
                mapOf(
                    "adminPermissions.$targetUid" to permissions.map { it.wireValue },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.UPDATE, roomRef.path)
            Result.failure(e)
        }
    }

    suspend fun setUserAwayStatus(roomId: String, userId: String, away: Boolean): Result<Unit> {
        val roomRef = db.collection("voice_rooms").document(roomId)
        return try {
            requireUid()
            roomRef.update(
                mapOf(
                    "awayUserIds" to if (away) FieldValue.arrayUnion(userId) else FieldValue.arrayRemove(userId),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.logFirestoreError(e, OperationType.UPDATE, roomRef.path)
            Result.failure(e)
        }
    }

    suspend fun postSystemNotice(roomId: String, body: String): Result<Unit> {
        return try {
            val uid = requireUid()
            postSystemMessageInternal(roomId, uid, body)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun postSystemMessageInternal(roomId: String, actorUid: String, body: String) {
        val clean = body.trim().take(500)
        if (clean.isEmpty()) return
        val msgRef = db.collection("voice_rooms").document(roomId).collection("messages").document()
        msgRef.set(
            mapOf(
                "roomId" to roomId,
                "senderId" to actorUid,
                "senderName" to "YUKI System",
                "senderAvatar" to "",
                "type" to RoomMessageType.SYSTEM.wireValue,
                "body" to clean,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    companion object {
        const val MAX_ACTIVE_ROOMS_PER_OWNER = 3
    }
}
