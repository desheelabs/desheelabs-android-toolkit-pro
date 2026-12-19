package com.desheelabs.androidtoolkit;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Immutable, offline starter catalogue. No Android SDK dependencies in the plugin itself. */
public final class TemplateCatalog {
    private TemplateCatalog() {}

    public record Template(String title, String category, String fileName, String note, String source) {
        public String displayFile(String name) { return fileName.replace("@NAME@", name); }
        public String render(String pkg, String name) {
            validate(pkg, name);
            return source.replace("@PACKAGE@", pkg).replace("@NAME@", name).strip() + "\n";
        }
        @Override public String toString() { return title; }
    }

    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");
    private static final Set<String> RESERVED = Set.of(
        "_","abstract","assert","boolean","break","byte","case","catch","char","class","const",
        "continue","default","do","double","else","enum","extends","final","finally","float",
        "for","goto","if","implements","import","instanceof","int","interface","long","native",
        "new","package","private","protected","public","return","short","static","strictfp",
        "super","switch","synchronized","this","throw","throws","transient","try","void",
        "volatile","while","true","false","null","record","sealed","permits","var","yield",
        "as","fun","in","is","object","typealias","val","when","by","constructor","init",
        "companion","data","suspend","actual","expect","internal","out","reified"
    );

    public static void validate(String pkg, String name) {
        if (pkg == null || pkg.isBlank() || pkg.length() > 200) {
            throw new IllegalArgumentException("Enter a valid package, e.g. com.example.app");
        }
        for (String part : pkg.split("\\.", -1)) {
            if (!IDENTIFIER.matcher(part).matches() || RESERVED.contains(part)) {
                throw new IllegalArgumentException("Package contains an invalid segment: " + part);
            }
        }
        if (name == null || name.length() > 100 || !IDENTIFIER.matcher(name).matches() || RESERVED.contains(name)
                || !Character.isUpperCase(name.charAt(0))) {
            throw new IllegalArgumentException("Class / screen name must start with an uppercase letter.");
        }
    }

    public static final List<Template> ALL = List.of(
        new Template("Kotlin class", "Kotlin & Java", "@NAME@.kt",
            "Plain Kotlin class. Add project-specific behaviour as needed.", """
            package @PACKAGE@

            class @NAME@(private val label: String) {
                fun displayName(): String = label.trim()
            }
            """),
        new Template("Java class", "Kotlin & Java", "@NAME@.java",
            "Plain Java starter. Place it in the matching source package.", """
            package @PACKAGE@;

            public final class @NAME@ {
                private final String label;

                public @NAME@(String label) {
                    this.label = java.util.Objects.requireNonNull(label);
                }

                public String getLabel() {
                    return label.trim();
                }
            }
            """),
        new Template("Compose Activity", "Compose", "@NAME@.kt",
            "Requires activity-compose and Material 3. Register the Activity if it is a new entry point.", """
            package @PACKAGE@

            import android.os.Bundle
            import androidx.activity.ComponentActivity
            import androidx.activity.compose.setContent
            import androidx.compose.material3.MaterialTheme
            import androidx.compose.material3.Surface
            import androidx.compose.material3.Text

            class @NAME@ : ComponentActivity() {
                override fun onCreate(savedInstanceState: Bundle?) {
                    super.onCreate(savedInstanceState)
                    setContent {
                        MaterialTheme {
                            Surface {
                                Text(text = "Hello Android")
                            }
                        }
                    }
                }
            }
            """),
        new Template("Compose counter screen", "Compose", "@NAME@.kt",
            "Requires Jetpack Compose and Material 3. Hoist state into a ViewModel for complex screens.", """
            package @PACKAGE@

            import androidx.compose.foundation.layout.*
            import androidx.compose.material3.*
            import androidx.compose.runtime.*
            import androidx.compose.runtime.saveable.rememberSaveable
            import androidx.compose.ui.Alignment
            import androidx.compose.ui.Modifier
            import androidx.compose.ui.unit.dp

            @Composable
            fun @NAME@(modifier: Modifier = Modifier) {
                var count by rememberSaveable { mutableIntStateOf(0) }
                Column(
                    modifier = modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = "Count: $count", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { count++ }) { Text("Increment") }
                    TextButton(onClick = { count = 0 }) { Text("Reset") }
                }
            }
            """),
        new Template("Compose navigation host", "Compose", "@NAME@.kt",
            "Requires navigation-compose and Material 3. Replace the example destinations with your screens.", """
            package @PACKAGE@

            import androidx.compose.material3.*
            import androidx.compose.runtime.Composable
            import androidx.navigation.compose.*

            @Composable
            fun @NAME@() {
                val nav = rememberNavController()
                NavHost(navController = nav, startDestination = "home") {
                    composable("home") {
                        Button(onClick = { nav.navigate("details") }) { Text("Open details") }
                    }
                    composable("details") {
                        Button(onClick = { nav.popBackStack() }) { Text("Go back") }
                    }
                }
            }
            """),
        new Template("StateFlow ViewModel", "Architecture", "@NAME@.kt",
            "Requires lifecycle-viewmodel-ktx and kotlinx-coroutines. Observe state from your UI.", """
            package @PACKAGE@

            import androidx.lifecycle.ViewModel
            import kotlinx.coroutines.flow.MutableStateFlow
            import kotlinx.coroutines.flow.StateFlow
            import kotlinx.coroutines.flow.asStateFlow
            import kotlinx.coroutines.flow.update

            data class @NAME@State(val query: String = "", val loading: Boolean = false)

            class @NAME@ : ViewModel() {
                private val _state = MutableStateFlow(@NAME@State())
                val state: StateFlow<@NAME@State> = _state.asStateFlow()

                fun onQueryChanged(query: String) {
                    _state.update { it.copy(query = query) }
                }
            }
            """),
        new Template("Repository interface", "Architecture", "@NAME@.kt",
            "Requires kotlinx-coroutines. Replace the in-memory implementation with your data source.", """
            package @PACKAGE@

            import kotlinx.coroutines.flow.Flow
            import kotlinx.coroutines.flow.MutableStateFlow
            import kotlinx.coroutines.flow.update

            interface @NAME@ {
                fun observeItems(): Flow<List<String>>
                suspend fun addItem(item: String)
            }

            class InMemory@NAME@ : @NAME@ {
                private val items = MutableStateFlow<List<String>>(emptyList())
                override fun observeItems(): Flow<List<String>> = items
                override suspend fun addItem(item: String) {
                    items.update { it + item }
                }
            }
            """),
        new Template("Room database starter", "Data & network", "@NAME@.kt",
            "Requires Room runtime, Room KTX and KSP compiler configuration. Define migrations before schema changes.", """
            package @PACKAGE@

            import androidx.room.*
            import kotlinx.coroutines.flow.Flow

            @Entity(tableName = "items")
            data class @NAME@Item(
                @PrimaryKey(autoGenerate = true) val id: Long = 0,
                val title: String
            )

            @Dao
            interface @NAME@Dao {
                @Query("SELECT * FROM items ORDER BY id DESC")
                fun observeAll(): Flow<List<@NAME@Item>>

                @Insert
                suspend fun insert(item: @NAME@Item): Long

                @Delete
                suspend fun delete(item: @NAME@Item)
            }

            @Database(entities = [@NAME@Item::class], version = 1, exportSchema = true)
            abstract class @NAME@ : RoomDatabase() {
                abstract fun itemDao(): @NAME@Dao
            }
            """),
        new Template("Retrofit API service", "Data & network", "@NAME@.kt",
            "Requires Retrofit and a configured JSON converter. Replace the example endpoint; never embed private API keys.", """
            package @PACKAGE@

            import retrofit2.http.GET
            import retrofit2.http.Path

            data class @NAME@Item(val id: Long, val name: String)

            interface @NAME@ {
                @GET("items")
                suspend fun listItems(): List<@NAME@Item>

                @GET("items/{id}")
                suspend fun getItem(@Path("id") id: Long): @NAME@Item
            }
            """),
        new Template("Hilt application", "Architecture", "@NAME@.kt",
            "Requires the Hilt Android Gradle plugin and compiler. Set android:name on the application in AndroidManifest.xml.", """
            package @PACKAGE@

            import android.app.Application
            import dagger.hilt.android.HiltAndroidApp

            @HiltAndroidApp
            class @NAME@ : Application()
            """),
        new Template("Hilt service module", "Architecture", "@NAME@.kt",
            "Requires Hilt and its compiler. Replace the example configuration with actual injectable dependencies.", """
            package @PACKAGE@

            import dagger.Module
            import dagger.Provides
            import dagger.hilt.InstallIn
            import dagger.hilt.components.SingletonComponent
            import javax.inject.Singleton

            data class @NAME@Config(val baseUrl: String)

            @Module
            @InstallIn(SingletonComponent::class)
            object @NAME@ {
                @Provides
                @Singleton
                fun provideConfig(): @NAME@Config = @NAME@Config("https://example.com/")
            }
            """),
        new Template("XML vertical layout", "Resources", "activity_main.xml",
            "Place in res/layout. Add the matching strings to res/values/strings.xml.", """
            <?xml version="1.0" encoding="utf-8"?>
            <LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:orientation="vertical"
                android:gravity="center"
                android:padding="24dp">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="@string/toolkit_title"
                    android:textSize="24sp" />

                <Button
                    android:id="@+id/primaryAction"
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:layout_marginTop="16dp"
                    android:text="@string/toolkit_continue" />
            </LinearLayout>
            """),
        new Template("English string resources", "Resources", "strings.xml",
            "Place in res/values. Merge these entries into existing resources instead of overwriting.", """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
                <string name="toolkit_title">Welcome</string>
                <string name="toolkit_continue">Continue</string>
                <string name="toolkit_cancel">Cancel</string>
                <string name="toolkit_settings">Settings</string>
            </resources>
            """),
        new Template("Hindi string resources", "Resources", "strings.xml",
            "Place in res/values-hi. Use the same resource names as the default values.", """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
                <string name="toolkit_title">स्वागत है</string>
                <string name="toolkit_continue">आगे बढ़ें</string>
                <string name="toolkit_cancel">रद्द करें</string>
                <string name="toolkit_settings">सेटिंग्स</string>
            </resources>
            """),
        new Template("Manifest network permission", "Manifest & Gradle", "manifest-network.xml",
            "Insert inside the existing manifest, outside application; this is a fragment, not a full manifest.", """
            <uses-permission android:name="android.permission.INTERNET" />
            <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
            """),
        new Template("Manifest notifications", "Manifest & Gradle", "manifest-notifications.xml",
            "Insert inside manifest. Android 13+ requires requesting POST_NOTIFICATIONS at runtime where applicable.", """
            <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
            """),
        new Template("Runtime notification request", "Kotlin & Java", "@NAME@.kt",
            "Requires activity-compose/material3 and Android SDK 33+. Explain the permission before requesting it.", """
            package @PACKAGE@

            import android.Manifest
            import android.os.Build
            import androidx.activity.compose.rememberLauncherForActivityResult
            import androidx.activity.result.contract.ActivityResultContracts
            import androidx.compose.material3.Button
            import androidx.compose.material3.Text
            import androidx.compose.runtime.Composable

            @Composable
            fun @NAME@(onResult: (Boolean) -> Unit) {
                val launcher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission(),
                    onResult
                )
                Button(onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onResult(true)
                    }
                }) { Text("Enable notifications") }
            }
            """),
        new Template("Gradle build types", "Manifest & Gradle", "build-types.gradle.kts",
            "Merge into the app module build.gradle.kts. Add application ID, SDK levels and signing separately.", """
            android {
                buildTypes {
                    getByName("debug") {
                        isDebuggable = true
                    }
                    getByName("release") {
                        isMinifyEnabled = true
                        proguardFiles(
                            getDefaultProguardFile("proguard-android-optimize.txt"),
                            "proguard-rules.pro"
                        )
                    }
                }
            }
            """),
        new Template("AdMob test banner", "Monetization", "@NAME@.kt",
            "Requires Google Mobile Ads SDK, test App ID and consent where required. Example uses a test ad unit only.", """
            package @PACKAGE@

            import android.content.Context
            import com.google.android.gms.ads.AdRequest
            import com.google.android.gms.ads.AdSize
            import com.google.android.gms.ads.AdView

            object @NAME@ {
                const val TEST_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"

                fun createBanner(context: Context): AdView = AdView(context).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = TEST_BANNER_ID
                    loadAd(AdRequest.Builder().build())
                }
            }
            """),
        new Template("Billing connection starter", "Monetization", "@NAME@.kt",
            "Requires Google Play Billing Library 8.x. This only opens a connection; implement purchase verification, acknowledgement and lifecycle cleanup separately.", """
            package @PACKAGE@

            import android.content.Context
            import com.android.billingclient.api.BillingClient
            import com.android.billingclient.api.BillingClientStateListener
            import com.android.billingclient.api.BillingResult
            import com.android.billingclient.api.PendingPurchasesParams
            import com.android.billingclient.api.PurchasesUpdatedListener

            class @NAME@(context: Context, listener: PurchasesUpdatedListener) {
                private val client = BillingClient.newBuilder(context.applicationContext)
                    .setListener(listener)
                    .enablePendingPurchases(
                        PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
                    )
                    .build()

                fun connect(onResult: (BillingResult) -> Unit, onDisconnected: () -> Unit) {
                    client.startConnection(object : BillingClientStateListener {
                        override fun onBillingSetupFinished(result: BillingResult) = onResult(result)
                        override fun onBillingServiceDisconnected() = onDisconnected()
                    })
                }

                fun close() = client.endConnection()
            }
            """)
    );
}
