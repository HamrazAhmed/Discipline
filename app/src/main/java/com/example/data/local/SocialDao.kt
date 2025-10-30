package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entities.ContentIdeaEntity
import com.example.data.local.entities.CreatorToolEntity
import com.example.data.local.entities.EmailIdentityEntity
import com.example.data.local.entities.PublicationEntity
import com.example.data.local.entities.SocialAccountEntity
import com.example.data.local.entities.SocialActionRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SocialDao {
    // Accounts
    @Query("SELECT * FROM social_accounts ORDER BY status ASC, platformName ASC")
    fun getAllAccounts(): Flow<List<SocialAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: SocialAccountEntity)

    @Update
    suspend fun updateAccount(account: SocialAccountEntity)

    @Delete
    suspend fun deleteAccount(account: SocialAccountEntity)

    // Daily Actions
    @Query("SELECT * FROM social_action_records WHERE actionDate = :date")
    fun getActionsForDate(date: String): Flow<List<SocialActionRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActionRecord(record: SocialActionRecordEntity)

    @Query("DELETE FROM social_action_records WHERE socialAccountId = :accountId AND actionDate = :date AND actionName = :actionName")
    suspend fun deleteActionRecord(accountId: String, date: String, actionName: String)

    // Email Identities
    @Query("SELECT * FROM email_identities ORDER BY label ASC")
    fun getAllEmailIdentities(): Flow<List<EmailIdentityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmailIdentity(identity: EmailIdentityEntity)

    // Creator Tools
    @Query("SELECT * FROM creator_tools ORDER BY name ASC")
    fun getAllCreatorTools(): Flow<List<CreatorToolEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreatorTool(tool: CreatorToolEntity)

    // Content Ideas
    @Query("SELECT * FROM content_ideas ORDER BY createdAt DESC")
    fun getAllContentIdeas(): Flow<List<ContentIdeaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContentIdea(idea: ContentIdeaEntity)

    @Update
    suspend fun updateContentIdea(idea: ContentIdeaEntity)

    // Publications
    @Query("SELECT * FROM publications ORDER BY createdAt DESC")
    fun getAllPublications(): Flow<List<PublicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPublication(publication: PublicationEntity)

    // Snapshots
    @Query("SELECT * FROM social_accounts")
    suspend fun getAllAccountsSnapshot(): List<SocialAccountEntity>

    @Query("SELECT * FROM content_ideas")
    suspend fun getAllContentIdeasSnapshot(): List<ContentIdeaEntity>
}
