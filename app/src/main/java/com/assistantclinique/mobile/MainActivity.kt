package com.assistantclinique.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.assistantclinique.mobile.data.codes.ClinicalCodeRegistry
import com.assistantclinique.mobile.data.db.AppDatabase
import com.assistantclinique.mobile.data.db.entities.EventType
import com.assistantclinique.mobile.ui.*
import com.assistantclinique.mobile.ui.navigation.Screen
import com.assistantclinique.mobile.viewmodel.AppStateViewModel
import com.assistantclinique.mobile.viewmodel.AppViewModelFactory
import com.assistantclinique.mobile.voice.VoiceCodeMatcher
import com.assistantclinique.mobile.viewmodel.DrugViewModel
import com.assistantclinique.mobile.viewmodel.ProtocolViewModel
import com.assistantclinique.mobile.viewmodel.TimelineViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = AppDatabase.get(applicationContext)
        val factory = AppViewModelFactory(db)

        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                val appState: AppStateViewModel = viewModel(factory = factory)

                NavHost(navController, startDestination = Screen.PatientList.route) {
                    composable(Screen.PatientList.route) {
                        PatientListScreen(
                            viewModel = appState,
                            onOpenPatient = { id -> navController.navigate(Screen.Timeline.routeFor(id)) },
                            onNewPatient = { navController.navigate(Screen.NewPatient.route) },
                            onOpenProtocols = { navController.navigate(Screen.Protocols.route) },
                        )
                    }

                    composable(Screen.NewPatient.route) {
                        NewPatientScreen(
                            onCreate = { patient ->
                                appState.upsertPatient(patient)
                                navController.popBackStack()
                                navController.navigate(Screen.Timeline.routeFor(patient.id))
                            },
                            onCancel = { navController.popBackStack() },
                        )
                    }

                    composable(
                        Screen.Timeline.route,
                        arguments = listOf(navArgument("patientId") { type = NavType.StringType }),
                    ) { backStackEntry ->
                        val patientId = backStackEntry.arguments?.getString("patientId") ?: return@composable
                        val timelineVm: TimelineViewModel = viewModel(
                            key = "timeline_$patientId",
                            factory = factory,
                        )
                        val patients by appState.openPatients.collectAsState()
                        val patient = patients.firstOrNull { it.id == patientId }

                        timelineVm.bindPatient(patientId)
                        val events by timelineVm.events.collectAsState()

                        TimelineScreen(
                            patientLabel = patient?.label ?: patientId,
                            events = events,
                            onAddEvent = { navController.navigate(Screen.AddEvent.routeFor(patientId)) },
                            onVoiceEventConfirmed = { text ->
                                // Routage par mots-clés locaux (VoiceCodeMatcher) ; si rien
                                // ne correspond, repli en symptôme texte libre (code DICTEE).
                                val match = VoiceCodeMatcher.match(text)
                                if (match != null) {
                                    timelineVm.addEvent(
                                        type = match.code.type,
                                        code = match.code.code,
                                        value = match.extractedNumericValue ?: text,
                                        unit = match.code.unit,
                                        enteredViaVoice = true,
                                    )
                                } else {
                                    timelineVm.addEvent(
                                        type = EventType.SYMPTOME,
                                        code = "DICTEE",
                                        value = text,
                                        unit = null,
                                        enteredViaVoice = true,
                                    )
                                }
                            },
                            onOpenRecord = { navController.navigate(Screen.PatientRecord.routeFor(patientId)) },
                            onOpenBodyMap = { navController.navigate(Screen.BodyMap.routeFor(patientId)) },
                        )
                    }

                    composable(
                        Screen.AddEvent.route,
                        arguments = listOf(navArgument("patientId") { type = NavType.StringType }),
                    ) { backStackEntry ->
                        val patientId = backStackEntry.arguments?.getString("patientId") ?: return@composable
                        val timelineVm: TimelineViewModel = viewModel(
                            key = "timeline_$patientId",
                            factory = factory,
                        )
                        timelineVm.bindPatient(patientId)

                        AddEventScreen(
                            onSave = { type, code, value, unit ->
                                timelineVm.addEvent(type, code, value, unit)
                                navController.popBackStack()
                            },
                            onCancel = { navController.popBackStack() },
                        )
                    }

                    composable(
                        Screen.PatientRecord.route,
                        arguments = listOf(navArgument("patientId") { type = NavType.StringType }),
                    ) { backStackEntry ->
                        val patientId = backStackEntry.arguments?.getString("patientId") ?: return@composable
                        val patients by appState.openPatients.collectAsState()
                        val patient = patients.firstOrNull { it.id == patientId }
                        val timelineVm: TimelineViewModel = viewModel(
                            key = "timeline_$patientId",
                            factory = factory,
                        )
                        timelineVm.bindPatient(patientId)
                        val events by timelineVm.events.collectAsState()

                        if (patient != null) {
                            PatientRecordScreen(
                                patient = patient,
                                events = events,
                                onSave = { updated -> appState.upsertPatient(updated) },
                                onBack = { navController.popBackStack() },
                                onOpenDrugFormulary = { navController.navigate(Screen.DrugFormulary.routeFor(patientId)) },
                            )
                        }
                    }

                    composable(
                        Screen.DrugFormulary.route,
                        arguments = listOf(navArgument("patientId") { type = NavType.StringType }),
                    ) { backStackEntry ->
                        val patientId = backStackEntry.arguments?.getString("patientId") ?: return@composable
                        val drugVm: DrugViewModel = viewModel(factory = factory)
                        val drugs by drugVm.drugs.collectAsState()
                        DrugFormularyScreen(
                            drugs = drugs,
                            onOpenDrug = { drugId -> navController.navigate(Screen.DoseCalculator.routeFor(patientId, drugId)) },
                            onImport = { navController.navigate(Screen.DrugImport.routeFor(patientId)) },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(
                        Screen.DrugImport.route,
                        arguments = listOf(navArgument("patientId") { type = NavType.StringType }),
                    ) {
                        val drugVm: DrugViewModel = viewModel(factory = factory)
                        DrugImportScreen(
                            onImport = { json, onResult -> drugVm.importMany(json, onResult) },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(
                        Screen.DoseCalculator.route,
                        arguments = listOf(
                            navArgument("patientId") { type = NavType.StringType },
                            navArgument("drugId") { type = NavType.StringType },
                        ),
                    ) { backStackEntry ->
                        val patientId = backStackEntry.arguments?.getString("patientId") ?: return@composable
                        val drugId = backStackEntry.arguments?.getString("drugId") ?: return@composable
                        val drugVm: DrugViewModel = viewModel(factory = factory)
                        val drugs by drugVm.drugs.collectAsState()
                        val drug = drugs.firstOrNull { it.drugId == drugId }
                        val patients by appState.openPatients.collectAsState()
                        val patient = patients.firstOrNull { it.id == patientId }

                        if (drug != null) {
                            DoseCalculatorScreen(drug = drug, patient = patient, onBack = { navController.popBackStack() })
                        }
                    }

                    composable(
                        Screen.BodyMap.route,
                        arguments = listOf(navArgument("patientId") { type = NavType.StringType }),
                    ) { backStackEntry ->
                        val patientId = backStackEntry.arguments?.getString("patientId") ?: return@composable
                        val timelineVm: TimelineViewModel = viewModel(key = "timeline_$patientId", factory = factory)
                        timelineVm.bindPatient(patientId)

                        BodyMapScreen(
                            symptomOptions = ClinicalCodeRegistry.SYMPTOMES,
                            onSymptomSelected = { region, code ->
                                timelineVm.addEvent(
                                    type = EventType.SYMPTOME,
                                    code = code.code,
                                    value = region.label,
                                    unit = null,
                                )
                            },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Screen.Protocols.route) {
                        val protocolVm: ProtocolViewModel = viewModel(factory = factory)
                        val protocols by protocolVm.protocols.collectAsState()
                        ProtocolListScreen(
                            protocols = protocols,
                            onOpen = { id -> navController.navigate(Screen.ProtocolDetail.routeFor(id)) },
                            onNewProtocol = { navController.navigate(Screen.NewProtocol.route) },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(Screen.NewProtocol.route) {
                        val protocolVm: ProtocolViewModel = viewModel(factory = factory)
                        ProtocolEditScreen(
                            onSave = { protocol, onResult -> protocolVm.save(protocol, onResult) },
                            onBack = { navController.popBackStack() },
                        )
                    }

                    composable(
                        Screen.ProtocolDetail.route,
                        arguments = listOf(navArgument("protocolId") { type = NavType.StringType }),
                    ) { backStackEntry ->
                        val protocolId = backStackEntry.arguments?.getString("protocolId") ?: return@composable
                        val protocolVm: ProtocolViewModel = viewModel(factory = factory)
                        val protocols by protocolVm.protocols.collectAsState()
                        val protocol = protocols.firstOrNull { it.id == protocolId }

                        val activePatientId by appState.activePatientId.collectAsState()
                        val events = if (activePatientId != null) {
                            val timelineVm: TimelineViewModel = viewModel(
                                key = "timeline_$activePatientId",
                                factory = factory,
                            )
                            timelineVm.bindPatient(activePatientId!!)
                            timelineVm.events.collectAsState().value
                        } else emptyList()

                        if (protocol != null) {
                            ProtocolDetailScreen(protocol = protocol, recentEvents = events, onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
