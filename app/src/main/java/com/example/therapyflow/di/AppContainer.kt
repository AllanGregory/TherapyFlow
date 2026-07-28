package com.example.therapyflow.di

import android.content.Context
import androidx.room.Room
import com.example.therapyflow.data.datasource.AppDatabase
import com.example.therapyflow.data.datasource.MIGRATION_7_8
import com.example.therapyflow.data.datasource.PixPreferencesDataSource
import com.example.therapyflow.data.datasource.SettingsPreferencesDataSource
import com.example.therapyflow.data.repository.AvailabilityRepositoryImpl
import com.example.therapyflow.data.repository.AuthRepositoryImpl
import com.example.therapyflow.data.repository.BackupRepositoryImpl
import com.example.therapyflow.data.repository.PatientRepositoryImpl
import com.example.therapyflow.data.repository.PixRepositoryImpl
import com.example.therapyflow.data.repository.PsychologistRepositoryImpl
import com.example.therapyflow.data.repository.ReportFileRepositoryImpl
import com.example.therapyflow.data.repository.ScheduleBlockRepositoryImpl
import com.example.therapyflow.data.repository.SettingsRepositoryImpl
import com.example.therapyflow.data.repository.TherapySessionRepositoryImpl
import com.example.therapyflow.data.repository.UserRepositoryImpl
import com.example.therapyflow.data.repository.WhatsAppScheduleRepositoryImpl
import com.example.therapyflow.data.repository.WorkspaceRepositoryImpl
import com.example.therapyflow.domain.repository.AvailabilityRepository
import com.example.therapyflow.domain.repository.AuthRepository
import com.example.therapyflow.domain.repository.BackupRepository
import com.example.therapyflow.domain.repository.PatientRepository
import com.example.therapyflow.domain.repository.PixRepository
import com.example.therapyflow.domain.repository.PsychologistRepository
import com.example.therapyflow.domain.repository.ReportFileRepository
import com.example.therapyflow.domain.repository.ScheduleBlockRepository
import com.example.therapyflow.domain.repository.SettingsRepository
import com.example.therapyflow.domain.repository.TherapySessionRepository
import com.example.therapyflow.domain.repository.UserRepository
import com.example.therapyflow.domain.repository.WhatsAppScheduleRepository
import com.example.therapyflow.domain.repository.WorkspaceRepository
import com.example.therapyflow.domain.usecase.BuildReportSummaryUseCase
import com.example.therapyflow.domain.usecase.BuildWhatsAppMessagesUseCase
import com.example.therapyflow.domain.usecase.ActivatePatientAccountUseCase
import com.example.therapyflow.domain.usecase.ChangePatientPasswordUseCase
import com.example.therapyflow.domain.usecase.CreateBackupUseCase
import com.example.therapyflow.domain.usecase.DeleteAvailabilityUseCase
import com.example.therapyflow.domain.usecase.DeletePsychologistUseCase
import com.example.therapyflow.domain.usecase.DeletePatientUseCase
import com.example.therapyflow.domain.usecase.DeleteScheduleBlockUseCase
import com.example.therapyflow.domain.usecase.DeleteTherapySessionUseCase
import com.example.therapyflow.domain.usecase.DeleteWhatsAppScheduleUseCase
import com.example.therapyflow.domain.usecase.DeleteWorkspaceUseCase
import com.example.therapyflow.domain.usecase.ExportIrReceiptUseCase
import com.example.therapyflow.domain.usecase.ExportReportCsvUseCase
import com.example.therapyflow.domain.usecase.ExportReportPdfUseCase
import com.example.therapyflow.domain.usecase.GenerateAgendaSlotsUseCase
import com.example.therapyflow.domain.usecase.GeneratePatientActivationCodeUseCase
import com.example.therapyflow.domain.usecase.GeneratePixCopyPasteUseCase
import com.example.therapyflow.domain.usecase.LoginUseCase
import com.example.therapyflow.domain.usecase.ObserveAvailabilitiesUseCase
import com.example.therapyflow.domain.usecase.ObserveAppSettingsUseCase
import com.example.therapyflow.domain.usecase.ObserveFinancialSummaryUseCase
import com.example.therapyflow.domain.usecase.ObservePatientsUseCase
import com.example.therapyflow.domain.usecase.ObservePatientDashboardUseCase
import com.example.therapyflow.domain.usecase.ObservePixSettingsUseCase
import com.example.therapyflow.domain.usecase.ObservePsychologistDashboardUseCase
import com.example.therapyflow.domain.usecase.ObservePsychologistsUseCase
import com.example.therapyflow.domain.usecase.ObserveScheduleBlocksUseCase
import com.example.therapyflow.domain.usecase.ObserveTherapySessionsUseCase
import com.example.therapyflow.domain.usecase.ObserveWhatsAppSchedulesUseCase
import com.example.therapyflow.domain.usecase.ObserveWorkspacesUseCase
import com.example.therapyflow.domain.usecase.RegeneratePatientActivationCodeUseCase
import com.example.therapyflow.domain.usecase.SaveAvailabilityUseCase
import com.example.therapyflow.domain.usecase.RestoreBackupUseCase
import com.example.therapyflow.domain.usecase.SaveAppSettingsUseCase
import com.example.therapyflow.domain.usecase.SavePatientUseCase
import com.example.therapyflow.domain.usecase.SavePixSettingsUseCase
import com.example.therapyflow.domain.usecase.SavePsychologistUseCase
import com.example.therapyflow.domain.usecase.SaveScheduleBlockUseCase
import com.example.therapyflow.domain.usecase.SaveTherapySessionUseCase
import com.example.therapyflow.domain.usecase.SaveWhatsAppScheduleUseCase
import com.example.therapyflow.domain.usecase.SaveWorkspaceUseCase
import com.example.therapyflow.domain.usecase.SeedLoginUsersUseCase
import com.example.therapyflow.domain.usecase.UpdateSessionPaymentUseCase

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: AppDatabase = Room.databaseBuilder(
        appContext,
        AppDatabase::class.java,
        "therapyflow.db"
    )
        .addMigrations(MIGRATION_7_8)
        .build()

    val workspaceRepository: WorkspaceRepository = WorkspaceRepositoryImpl(
        workspaceDao = database.workspaceDao()
    )

    val userRepository: UserRepository = UserRepositoryImpl(
        userDao = database.userDao()
    )

    val psychologistRepository: PsychologistRepository = PsychologistRepositoryImpl(
        psychologistDao = database.psychologistDao()
    )

    val patientRepository: PatientRepository = PatientRepositoryImpl(
        patientDao = database.patientDao()
    )

    val availabilityRepository: AvailabilityRepository = AvailabilityRepositoryImpl(
        availabilityDao = database.availabilityDao()
    )

    val therapySessionRepository: TherapySessionRepository = TherapySessionRepositoryImpl(
        therapySessionDao = database.therapySessionDao()
    )

    val scheduleBlockRepository: ScheduleBlockRepository = ScheduleBlockRepositoryImpl(
        scheduleBlockDao = database.scheduleBlockDao()
    )

    val whatsAppScheduleRepository: WhatsAppScheduleRepository = WhatsAppScheduleRepositoryImpl(
        whatsAppScheduleDao = database.whatsAppScheduleDao()
    )

    private val pixPreferencesDataSource = PixPreferencesDataSource(appContext)

    val pixRepository: PixRepository = PixRepositoryImpl(
        dataSource = pixPreferencesDataSource
    )

    private val settingsPreferencesDataSource = SettingsPreferencesDataSource(appContext)

    val settingsRepository: SettingsRepository = SettingsRepositoryImpl(
        dataSource = settingsPreferencesDataSource
    )

    val backupRepository: BackupRepository = BackupRepositoryImpl(appContext)

    val reportFileRepository: ReportFileRepository = ReportFileRepositoryImpl(appContext)

    private val authRepository: AuthRepository = AuthRepositoryImpl(
        userDao = database.userDao(),
        patientDao = database.patientDao()
    )

    val loginUseCase: LoginUseCase = LoginUseCase(authRepository)
    val seedLoginUsersUseCase: SeedLoginUsersUseCase = SeedLoginUsersUseCase(authRepository)
    val activatePatientAccountUseCase: ActivatePatientAccountUseCase = ActivatePatientAccountUseCase(
        patientRepository = patientRepository,
        userRepository = userRepository
    )

    val observeWorkspacesUseCase: ObserveWorkspacesUseCase = ObserveWorkspacesUseCase(workspaceRepository)
    val saveWorkspaceUseCase: SaveWorkspaceUseCase = SaveWorkspaceUseCase(workspaceRepository)
    val deleteWorkspaceUseCase: DeleteWorkspaceUseCase = DeleteWorkspaceUseCase(workspaceRepository)
    val observePsychologistsUseCase: ObservePsychologistsUseCase = ObservePsychologistsUseCase(psychologistRepository)
    val savePsychologistUseCase: SavePsychologistUseCase = SavePsychologistUseCase(psychologistRepository)
    val deletePsychologistUseCase: DeletePsychologistUseCase = DeletePsychologistUseCase(psychologistRepository)
    val observePatientsUseCase: ObservePatientsUseCase = ObservePatientsUseCase(patientRepository)
    val observePatientDashboardUseCase: ObservePatientDashboardUseCase = ObservePatientDashboardUseCase(
        patientRepository = patientRepository,
        therapySessionRepository = therapySessionRepository
    )
    val observePsychologistDashboardUseCase: ObservePsychologistDashboardUseCase = ObservePsychologistDashboardUseCase(
        therapySessionRepository = therapySessionRepository,
        patientRepository = patientRepository
    )
    val generatePatientActivationCodeUseCase: GeneratePatientActivationCodeUseCase =
        GeneratePatientActivationCodeUseCase(patientRepository)
    val regeneratePatientActivationCodeUseCase: RegeneratePatientActivationCodeUseCase =
        RegeneratePatientActivationCodeUseCase(
            patientRepository = patientRepository,
            generatePatientActivationCodeUseCase = generatePatientActivationCodeUseCase
        )
    val savePatientUseCase: SavePatientUseCase = SavePatientUseCase(
        patientRepository = patientRepository,
        generatePatientActivationCodeUseCase = generatePatientActivationCodeUseCase
    )
    val deletePatientUseCase: DeletePatientUseCase = DeletePatientUseCase(patientRepository)
    val changePatientPasswordUseCase: ChangePatientPasswordUseCase = ChangePatientPasswordUseCase(userRepository)
    val observeTherapySessionsUseCase: ObserveTherapySessionsUseCase = ObserveTherapySessionsUseCase(therapySessionRepository)
    val observeFinancialSummaryUseCase: ObserveFinancialSummaryUseCase = ObserveFinancialSummaryUseCase(therapySessionRepository)
    val saveTherapySessionUseCase: SaveTherapySessionUseCase = SaveTherapySessionUseCase(
        therapySessionRepository = therapySessionRepository,
        availabilityRepository = availabilityRepository,
        scheduleBlockRepository = scheduleBlockRepository
    )
    val updateSessionPaymentUseCase: UpdateSessionPaymentUseCase = UpdateSessionPaymentUseCase(therapySessionRepository)
    val deleteTherapySessionUseCase: DeleteTherapySessionUseCase = DeleteTherapySessionUseCase(therapySessionRepository)
    val observeAvailabilitiesUseCase: ObserveAvailabilitiesUseCase = ObserveAvailabilitiesUseCase(availabilityRepository)
    val saveAvailabilityUseCase: SaveAvailabilityUseCase = SaveAvailabilityUseCase(availabilityRepository)
    val deleteAvailabilityUseCase: DeleteAvailabilityUseCase = DeleteAvailabilityUseCase(availabilityRepository)
    val observeScheduleBlocksUseCase: ObserveScheduleBlocksUseCase = ObserveScheduleBlocksUseCase(scheduleBlockRepository)
    val saveScheduleBlockUseCase: SaveScheduleBlockUseCase = SaveScheduleBlockUseCase(scheduleBlockRepository)
    val deleteScheduleBlockUseCase: DeleteScheduleBlockUseCase = DeleteScheduleBlockUseCase(scheduleBlockRepository)
    val generateAgendaSlotsUseCase: GenerateAgendaSlotsUseCase = GenerateAgendaSlotsUseCase()
    val observePixSettingsUseCase: ObservePixSettingsUseCase = ObservePixSettingsUseCase(pixRepository)
    val savePixSettingsUseCase: SavePixSettingsUseCase = SavePixSettingsUseCase(pixRepository)
    val generatePixCopyPasteUseCase: GeneratePixCopyPasteUseCase = GeneratePixCopyPasteUseCase()
    val observeWhatsAppSchedulesUseCase: ObserveWhatsAppSchedulesUseCase = ObserveWhatsAppSchedulesUseCase(whatsAppScheduleRepository)
    val saveWhatsAppScheduleUseCase: SaveWhatsAppScheduleUseCase = SaveWhatsAppScheduleUseCase(whatsAppScheduleRepository)
    val deleteWhatsAppScheduleUseCase: DeleteWhatsAppScheduleUseCase = DeleteWhatsAppScheduleUseCase(whatsAppScheduleRepository)
    val buildWhatsAppMessagesUseCase: BuildWhatsAppMessagesUseCase = BuildWhatsAppMessagesUseCase()
    val buildReportSummaryUseCase: BuildReportSummaryUseCase = BuildReportSummaryUseCase()
    val exportReportCsvUseCase: ExportReportCsvUseCase = ExportReportCsvUseCase(reportFileRepository)
    val exportReportPdfUseCase: ExportReportPdfUseCase = ExportReportPdfUseCase(reportFileRepository)
    val exportIrReceiptUseCase: ExportIrReceiptUseCase = ExportIrReceiptUseCase(reportFileRepository)
    val observeAppSettingsUseCase: ObserveAppSettingsUseCase = ObserveAppSettingsUseCase(settingsRepository)
    val saveAppSettingsUseCase: SaveAppSettingsUseCase = SaveAppSettingsUseCase(settingsRepository)
    val createBackupUseCase: CreateBackupUseCase = CreateBackupUseCase(backupRepository)
    val restoreBackupUseCase: RestoreBackupUseCase = RestoreBackupUseCase(backupRepository)
}
