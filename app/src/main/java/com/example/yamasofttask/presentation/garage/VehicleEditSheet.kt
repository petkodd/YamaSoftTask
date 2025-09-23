package com.example.yamasofttask.presentation.garage

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.yamasofttask.domain.model.Vehicle
import com.example.yamasofttask.domain.validation.VehicleValidator
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

@Composable
fun VehicleEditSheet(
    initial: Vehicle?,
    onDismiss: () -> Unit,
    onSave: (Vehicle) -> Unit
) {
    val context = LocalContext.current

    var name by remember { mutableStateOf(TextFieldValue(initial?.name.orEmpty())) }
    var make by remember { mutableStateOf(TextFieldValue(initial?.make.orEmpty())) }
    var model by remember { mutableStateOf(TextFieldValue(initial?.model.orEmpty())) }
    var year by remember { mutableStateOf(TextFieldValue(if (initial?.year == null || initial.year == 0) "" else initial.year.toString())) }
    var vin by remember { mutableStateOf(TextFieldValue(initial?.vin.orEmpty())) }
    var fuelType by remember { mutableStateOf(TextFieldValue(initial?.fuelType.orEmpty())) }
    var photoUri by remember { mutableStateOf<Uri?>(initial?.heroUrl?.let { Uri.parse(it) }) }

    // Validation state
    var makeError by remember { mutableStateOf<String?>(null) }
    var modelError by remember { mutableStateOf<String?>(null) }
    var yearError by remember { mutableStateOf<String?>(null) }
    var vinError by remember { mutableStateOf<String?>(null) }

    fun validate(): Boolean {
        val errs = VehicleValidator.validateAll(
            make = make.text,
            model = model.text,
            yearText = year.text,
            vin = vin.text
        )
        makeError = errs.makeError
        modelError = errs.modelError
        yearError = errs.yearError
        vinError = errs.vinError
        return errs.isValid
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        photoUri = uri
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = if (initial == null) "Add Vehicle" else "Edit Vehicle",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(12.dp))
        Divider()
        Spacer(Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name (optional)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = make,
                onValueChange = { make = it; makeError = VehicleValidator.validateMake(make.text) },
                isError = makeError != null,
                supportingText = { makeError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                label = { Text("Make") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = model,
                onValueChange = { model = it; modelError = VehicleValidator.validateModel(model.text) },
                isError = modelError != null,
                supportingText = { modelError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                label = { Text("Model") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = year,
                onValueChange = { year = it; yearError = VehicleValidator.validateYear(year.text) },
                isError = yearError != null,
                supportingText = {
                    if (yearError != null) {
                        Text(yearError!!, color = MaterialTheme.colorScheme.error)
                    } else {
                        Text(VehicleValidator.yearHelperText(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                label = { Text("Year") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = vin,
                onValueChange = { vin = it; vinError = VehicleValidator.validateVin(vin.text) },
                isError = vinError != null,
                supportingText = {
                    if (vinError != null) {
                        Text(vinError!!, color = MaterialTheme.colorScheme.error)
                    } else {
                        Text(VehicleValidator.vinHelperText(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                label = { Text("VIN (optional)") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = fuelType,
                onValueChange = { fuelType = it },
                label = { Text("Fuel Type (optional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = {
                    pickImageLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }) {
                    Text(text = if (photoUri == null) "Pick image" else "Change image")
                }
                if (photoUri != null) {
                    Spacer(Modifier.size(12.dp))
                    AsyncImage(
                        model = photoUri,
                        contentDescription = "Selected image",
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
            Button(onClick = {
                if (validate()) {
                    // Persist selected image to internal storage to avoid permission issues
                    val persistedUriString = photoUri?.let { selected ->
                        try {
                            val input: InputStream? = context.contentResolver.openInputStream(selected)
                            val imagesDir = File(context.filesDir, "vehicle_images").apply { mkdirs() }
                            val file = File(imagesDir, "vehicle_${System.currentTimeMillis()}.jpg")
                            FileOutputStream(file).use { out ->
                                input?.copyTo(out)
                            }
                            file.toURI().toString()
                        } catch (_: Exception) {
                            null
                        }
                    }

                    onSave(
                        Vehicle(
                            id = initial?.id ?: 0,
                            name = name.text,
                            make = make.text,
                            model = model.text,
                            year = year.text.toIntOrNull() ?: 0,
                            vin = vin.text,
                            fuelType = fuelType.text,
                            heroUrl = persistedUriString ?: photoUri?.toString()
                        )
                    )
                }
            }) {
                Text("Save")
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}
