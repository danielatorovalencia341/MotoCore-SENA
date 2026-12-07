package com.motocore.mobile;

import android.content.Context;
import android.graphics.Bitmap;
import java.io.FileOutputStream;
import android.os.SystemClock;
import android.widget.TextView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class MotoCoreUiTest {
    private MockWebServer server;
    private ActivityScenario<MainActivity> scenario;
    private Context context;

    @Before public void setup() throws Exception {
        assertEquals("Ejecutar solamente contra servidor local simulado.",
            "http://127.0.0.1:18888/api",BuildConfig.API_BASE_URL);
        context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.getSharedPreferences("motocore_session",Context.MODE_PRIVATE).edit().clear().commit();
        server=new MockWebServer();server.start(18888);
    }
    @After public void cleanup() throws Exception {
        if(scenario!=null)scenario.close();
        if(server!=null)server.shutdown();
        if(context!=null)context.getSharedPreferences("motocore_session",Context.MODE_PRIVATE).edit().clear().commit();
    }
    private void reply(String json) {
        server.enqueue(new MockResponse().setHeader("Content-Type","application/json").setBody(json));
    }
    private void launch() {scenario=ActivityScenario.launch(MainActivity.class);}
    private void seedGarage() {
        context.getSharedPreferences("motocore_session",Context.MODE_PRIVATE).edit()
            .putString("access_token","test-token").putString("email","u@example.test").commit();
        reply("[{\"id\":7,\"brand\":\"Yamaha\",\"model\":\"FZ\",\"modelYear\":2026,\"plate\":\"ABC12D\",\"odometerKm\":12500}]");
        reply("[]");
        launch(); waitForText(context.getString(R.string.empty_maintenance));
        assertEquals(2,server.getRequestCount());
    }
    private void waitForText(String text) {
        long end=SystemClock.uptimeMillis()+15000;
        Throwable last=null;
        while(SystemClock.uptimeMillis()<end) {
            try {onView(withText(text)).check(matches(isDisplayed()));return;}
            catch(RuntimeException|AssertionError e){last=e;SystemClock.sleep(150);}
        }
        throw new AssertionError("No se encontró: "+text,last);
    }
    private void checkGarageError(int message) {
        scenario.onActivity(a->assertEquals(a.getString(message),((TextView)a.findViewById(R.id.garageStatusMessage)).getText().toString()));
        assertEquals(2,server.getRequestCount());
    }
    private void checkDialogError(int message, String screenshot) throws Exception {
        onView(withId(R.id.formStatusMessage)).inRoot(isDialog())
            .check(matches(withText(message)))
            .check(matches(isDisplayed()));
        Bitmap frame = InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
        assertNotNull("Android debe entregar una captura de la ventana real.", frame);
        try (FileOutputStream output = context.openFileOutput(screenshot, Context.MODE_PRIVATE)) {
            assertTrue(frame.compress(Bitmap.CompressFormat.PNG, 100, output));
        } finally {
            frame.recycle();
        }
    }
    @Test public void registroVacioNoEnviaPeticion() {
        launch(); onView(withId(R.id.switchAuthButton)).perform(scrollTo(),click());
        onView(withId(R.id.authButton)).perform(scrollTo(),click());
        onView(withId(R.id.authStatusMessage)).check(matches(withText(R.string.required_fields)));
        assertEquals(0,server.getRequestCount());
    }
    @Test public void inicioYCierreSesion() {
        reply("{\"accessToken\":\"test-token\"}");reply("[]");launch();
        onView(withId(R.id.emailInput)).perform(scrollTo(),replaceText("u@example.test"),closeSoftKeyboard());
        onView(withId(R.id.passwordInput)).perform(scrollTo(),replaceText("TestOnly123!"),closeSoftKeyboard());
        onView(withId(R.id.authButton)).perform(scrollTo(),click());
        waitForText(context.getString(R.string.empty_motorcycles));
        onView(withId(R.id.logoutButton)).perform(scrollTo(),click());
        onView(withId(R.id.authPanel)).check(matches(isDisplayed()));
        assertEquals(2,server.getRequestCount());
    }
    @Test public void placaInvalidaNoEnviaPeticion() throws Exception {
        seedGarage();onView(withId(R.id.addMotorcycleButton)).perform(scrollTo(),click());
        onView(withId(R.id.brandInput)).inRoot(isDialog()).perform(replaceText("Yamaha"));
        onView(withId(R.id.modelInput)).inRoot(isDialog()).perform(replaceText("FZ"));
        onView(withId(R.id.plateInput)).inRoot(isDialog()).perform(replaceText("X"),closeSoftKeyboard());
        onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
        checkGarageError(R.string.invalid_motorcycle);
        checkDialogError(R.string.invalid_motorcycle, "I003-M010-formulario-corregido.png");
    }
    @Test public void mantenimientoSinCostoNoEnviaPeticion() throws Exception {
        seedGarage();onView(withId(R.id.addMaintenanceButton)).perform(scrollTo(),click());
        onView(withId(R.id.categoryInput)).inRoot(isDialog()).perform(replaceText("Aceite"));
        onView(withId(R.id.descriptionInput)).inRoot(isDialog()).perform(replaceText("Preventivo"));
        onView(withId(R.id.costInput)).inRoot(isDialog()).perform(replaceText(""),closeSoftKeyboard());
        onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click());
        checkGarageError(R.string.invalid_maintenance_numbers);
        checkDialogError(R.string.invalid_maintenance_numbers, "I004-M010-formulario-corregido.png");
    }
    @Test public void gastosConsultaModulo() {
        seedGarage();reply("[]");
        onView(withText("Gastos y combustible")).perform(scrollTo(),click());
        long deadline=SystemClock.uptimeMillis()+15000;
        while(server.getRequestCount()<3&&SystemClock.uptimeMillis()<deadline)SystemClock.sleep(100);
        assertEquals(3,server.getRequestCount());
        waitForText("Sin registros.");
    }
}
