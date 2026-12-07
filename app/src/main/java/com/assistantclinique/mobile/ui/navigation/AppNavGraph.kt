package com.assistantclinique.mobile.ui.navigation

sealed class Screen(val route: String) {
    object PatientList : Screen("patient_list")
    object Timeline : Screen("timeline/{patientId}") {
        fun routeFor(patientId: String) = "timeline/$patientId"
    }
    object NewPatient : Screen("new_patient")
    object AddEvent : Screen("add_event/{patientId}") {
        fun routeFor(patientId: String) = "add_event/$patientId"
    }
    object PatientRecord : Screen("patient_record/{patientId}") {
        fun routeFor(patientId: String) = "patient_record/$patientId"
    }
    object BodyMap : Screen("body_map/{patientId}") {
        fun routeFor(patientId: String) = "body_map/$patientId"
    }
    object Protocols : Screen("protocols")
    object NewProtocol : Screen("new_protocol")
    object DrugFormulary : Screen("drug_formulary/{patientId}") {
        fun routeFor(patientId: String) = "drug_formulary/$patientId"
    }
    object DrugImport : Screen("drug_import/{patientId}") {
        fun routeFor(patientId: String) = "drug_import/$patientId"
    }
    object DoseCalculator : Screen("dose_calc/{patientId}/{drugId}") {
        fun routeFor(patientId: String, drugId: String) = "dose_calc/$patientId/$drugId"
    }
    object ProtocolDetail : Screen("protocols/{protocolId}") {
        fun routeFor(protocolId: String) = "protocols/$protocolId"
    }
}
