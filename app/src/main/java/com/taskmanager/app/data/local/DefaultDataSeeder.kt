package com.taskmanager.app.data.local

import com.taskmanager.app.data.local.entity.SiteEntity
import com.taskmanager.app.data.local.entity.TaskDefinitionEntity
import com.taskmanager.app.domain.model.TaskType

object DefaultDataSeeder {

    val defaultTasks: List<TaskDefinitionEntity> = listOf(
        TaskDefinitionEntity(
            name = "First Submission of Attendance",
            type = TaskType.SITE_WISE,
            displayOrder = 1,
            isEnabled = true,
            isDefault = true
        ),
        TaskDefinitionEntity(
            name = "Billing Done / Billing Prepared",
            type = TaskType.SITE_WISE,
            displayOrder = 2,
            isEnabled = true,
            isDefault = true
        ),
        TaskDefinitionEntity(
            name = "Billing Print Done / Print Given",
            type = TaskType.SITE_WISE,
            displayOrder = 3,
            isEnabled = true,
            isDefault = true
        ),
        TaskDefinitionEntity(
            name = "Salary Sent to Shubham",
            type = TaskType.SITE_WISE,
            displayOrder = 4,
            isEnabled = true,
            isDefault = true
        ),
        TaskDefinitionEntity(
            name = "Salary Received from Shubham",
            type = TaskType.SITE_WISE,
            displayOrder = 5,
            isEnabled = true,
            isDefault = true
        ),
        TaskDefinitionEntity(
            name = "Salary Print Done / Salary Sheet Print Given",
            type = TaskType.SITE_WISE,
            displayOrder = 6,
            isEnabled = true,
            isDefault = true
        ),
        TaskDefinitionEntity(
            name = "Bill Delivered",
            type = TaskType.SITE_WISE,
            displayOrder = 7,
            isEnabled = true,
            isDefault = true
        ),
        TaskDefinitionEntity(
            name = "Site Details Prepared",
            type = TaskType.GLOBAL,
            displayOrder = 8,
            isEnabled = true,
            isDefault = true
        )
    )

    /**
     * Used ONLY in DEBUG/demo mode (BuildConfig.DEMO_MODE_AVAILABLE == true).
     * Never called automatically in production release builds.
     */
    fun buildDebugDemoSites(): List<SiteEntity> {
        val names = listOf(
            "Apex Industrial Park" to "Andheri East",
            "Bajaj Logistics Hub" to "Bhiwandi",
            "Crestwood Business Tower" to "Lower Parel",
            "Delta Packaging Plant" to "Turbhe MIDC",
            "Emerald Residency" to "Powai",
            "Falcon Cold Storage" to "Taloja",
            "Gateway Tech Campus" to "Airoli",
            "Horizon Medical Center" to "Thane West",
            "Indus Steel Depot" to "Kalamboli",
            "Jupiter Mall Annex" to "Ghatkopar",
            "Kestrel Warehousing" to "Panvel",
            "Lakeside Corporate Plaza" to "Mulund",
            "Meridian Textile Mill" to "Dombivli",
            "Nova Pharma Labs" to "Mahape",
            "Orion Auto Workshop" to "Kandivali",
            "Pacific Trade Center" to "Vashi",
            "Quantum Data Annex" to "Rabale",
            "Riverview Apartments" to "Kalyan",
            "Solstice Commercial Hub" to "Goregaon",
            "Titan Foundry Unit" to "Ambernath",
            "Unity Convention Hall" to "Sion",
            "Vanguard Printing Press" to "Wagle Estate",
            "Westgate Fuel Station" to "Borivali",
            "Xenon Electronics Yard" to "Chakan",
            "Yardsley Timber Depot" to "Byculla",
            "Zenith Retail Outlet" to "Dadar",
            "Atlas Cement Terminal" to "Ulhasnagar",
            "Beacon School Campus" to "Chembur",
            "Cobalt Engineering Shed" to "Khopoli",
            "Driftwood Marine Yard" to "Nhava Sheva"
        )
        return names.mapIndexed { index, (name, location) ->
            val num = (index + 1).toString().padStart(2, '0')
            SiteEntity(
                name = name,
                code = "ST-$num",
                location = location,
                contactPerson = if (index % 3 == 0) "Rajesh Nair" else if (index % 3 == 1) "Priya Deshmukh" else "Amit Kulkarni",
                notes = if (index % 5 == 0) "Submit printed bill before 10th." else "",
                isActive = true
            )
        }
    }
}
