<?php
class GCM {
 
    function __construct() {}
    
    public function sendMultiple($registration_id, $message) {
        $fields = array(
            'registration_ids' => $registration_id,
            'data' => $message,
        );
 
        return $this->sendPushNotification($fields);
    }
 
    // funzione che esegue una richiesta curl al server gcm
    private function sendPushNotification($fields) {
 
        require_once 'config.php';
        
        $url = 'https://gcm-http.googleapis.com/gcm/send';
 
        $headers = array(
            'Authorization: key=' . GOOGLE_API_KEY,
            'Content-Type: application/json'
        );
        
        $ch = curl_init();
 
        curl_setopt($ch, CURLOPT_URL, $url);
        curl_setopt($ch, CURLOPT_POST, true);
        curl_setopt($ch, CURLOPT_HTTPHEADER, $headers);
        curl_setopt($ch, CURLOPT_RETURNTRANSFER, true);
        curl_setopt($ch, CURLOPT_SSL_VERIFYPEER, false);
        curl_setopt($ch, CURLOPT_POSTFIELDS, json_encode($fields));
 
        $result = curl_exec($ch);
        if ($result === FALSE)
        	die('Curl failed: ' . curl_error($ch));
        
        curl_close($ch);
 
        return $result;
    }
}
?>