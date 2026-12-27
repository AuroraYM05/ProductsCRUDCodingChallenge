package com.aurora03.productsandboxcrud.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aurora03.productsandboxcrud.domain.model.Sandbox
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

// Creamos una propiedad de extensión para acceder a DataStore desde Context.
//
// preferencesDataStore crea y administra una instancia de DataStore.
// El nombre "sandbox_preferences" identifica el archivo donde se guardarán
// los datos localmente.
//
// Se declara fuera de la clase para evitar crear diferentes instancias
// de DataStore para el mismo archivo.
private val Context.dataStore by preferencesDataStore(
    name = "sandbox_preferences"
)

class SandboxDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {

    // Definimos las claves que identifican cada dato dentro de DataStore.
    //
    // Cada clave tiene un nombre y un tipo de dato.
    // En este caso, todos los valores que necesitamos guardar son String.
    private object PreferencesKeys {
        val SPACE_ID = stringPreferencesKey("space_id")
        val SLUG = stringPreferencesKey("slug")
        val TYPE = stringPreferencesKey("type")
        val EXPIRES_AT = stringPreferencesKey("expires_at")
        val USAGE = stringPreferencesKey("usage")

    }

    // Guarda los datos del sandbox en el almacenamiento local.
    //
    // suspend: la operación puede tardar y debe ejecutarse desde
    // una corrutina o desde otra función suspend.
    //
    // edit: permite modificar las preferencias de forma segura.
    //
    // sandbox: recibe el modelo de dominio con los datos que queremos guardar.
    suspend fun saveSandbox(sandbox: Sandbox) {

        context.dataStore.edit { preferences ->

            // Guardamos cada propiedad del sandbox usando su clave correspondiente.
            preferences[PreferencesKeys.SPACE_ID] = sandbox.spaceId
            preferences[PreferencesKeys.SLUG] = sandbox.slug
            preferences[PreferencesKeys.TYPE] = sandbox.type
            preferences[PreferencesKeys.EXPIRES_AT] = sandbox.expiresAt
            preferences[PreferencesKeys.USAGE] = sandbox.usage
        }
    }

    suspend fun clearSandbox(){
        //Se accede al almacenamiento local y modificamos sus preferencias.
        context.dataStore.edit { prefs ->
            prefs.remove(PreferencesKeys.SPACE_ID)
            prefs.remove(PreferencesKeys.SLUG)
            prefs.remove(PreferencesKeys.TYPE)
            prefs.remove(PreferencesKeys.EXPIRES_AT)
            prefs.remove(PreferencesKeys.USAGE)
        }
    }

    // Expone los datos almacenados como un Flow.
    //
    // Flow permite observar los cambios en DataStore.
    // Si los datos cambian, quienes estén recolectando este Flow
    // recibirán los nuevos valores.
    //
    // Sandbox? significa que puede devolver un Sandbox o null
    // cuando todavía no existe un sandbox guardado.
    val sandbox: Flow<Sandbox?> = context.dataStore.data.map { preferences ->

        // Recuperamos el identificador del sandbox.
        val spaceId = preferences[PreferencesKeys.SPACE_ID]

        // Si no existe un spaceId, significa que todavía no tenemos
        // un sandbox guardado.
        if (spaceId == null) {
            null
        } else {

            // Si existe el identificador, reconstruimos el modelo Sandbox
            // utilizando los valores almacenados en DataStore.
            Sandbox(
                spaceId = spaceId,
                slug = preferences[PreferencesKeys.SLUG].orEmpty(),
                type = preferences[PreferencesKeys.TYPE].orEmpty(),
                expiresAt = preferences[PreferencesKeys.EXPIRES_AT].orEmpty(),
                usage = preferences[PreferencesKeys.USAGE].orEmpty()
            )
        }
    }

    // Recupera únicamente el spaceId almacenado.
    //
    // first(): obtiene el primer valor emitido por el Flow y termina
    // la recolección.
    //
    // Lo utilizaremos cuando necesitemos realizar peticiones a la API
    // de productos y enviar el identificador en el header x-space-id.
    suspend fun getSpaceId(): String? {

        return context.dataStore.data.map { preferences ->

            // Buscamos el valor asociado a la clave SPACE_ID.
            preferences[PreferencesKeys.SPACE_ID]

        }.first()
    }
}
