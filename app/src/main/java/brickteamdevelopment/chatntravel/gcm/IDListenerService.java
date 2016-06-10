package brickteamdevelopment.chatntravel.gcm;

import android.content.Intent;
import android.util.Log;

import com.google.android.gms.iid.InstanceIDListenerService;

public class  IDListenerService extends InstanceIDListenerService {

    private static final String TAG = IDListenerService.class.getSimpleName();

    /**
     * Chiamato se il token instanceId viene aggiornato.
     * Cioò potrebbe avvenire se la sicurezza del token precedente è stata compromessa
     */
    @Override
    public void onTokenRefresh() {
        Log.e(TAG, "onTokenRefresh");
        Intent intent = new Intent(this, GcmIntentService.class);
        startService(intent);
    }
}
