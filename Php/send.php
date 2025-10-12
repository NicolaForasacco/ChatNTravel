<?php
    
if (isset($_POST['tag']) && $_POST['tag'] != '') {
    
    require_once 'db_handler.php';
    require_once 'push.php';
    require_once 'gcm.php';
    
    $tag 		= $_POST['tag'];
    
    $db 		= new DbHandler();
    $gcm 		= new GCM();
    $push 		= new Push();
    
    $response	= array("tag" => $tag,
    					"error" => FALSE);
 
    if ($tag == 'send') {
    
        $idRecipient 	= $_POST['idRecipient'];
        $text 			= $_POST['text'];
        $idSender 		= $_POST['idSender'];
        $sendedAt 		= $_POST['sendedAt'];
        $idMessage		= $_POST['mid']; 
        
        $data = array();
        $data['idSender'] 	= $idSender;
        $data['text'] 		= $text;
        $data['sendedAt'] 	= $sendedAt;

        $push->setTitle("ChatNTravelMessage");
        $push->setData($data);

        // Invio di un messaggio a un singolo utente
        $gcmregid				= $db->getUserGcm($idRecipient);
        $registration_ids 		= array();
        $registration_ids[0] 	= $gcmregid;
        
        if ($gcmregid != false) {
            $result = $gcm->sendMultiple($registration_ids, $push->getPush());
        	if($result){
            	$response["error"] 		= FALSE;
            	$response["error_msg"]	= "";
                $response["mid"]		= $idMessage;
                
            	echo json_encode($response);
            }else{
            	$response["error"] 		= TRUE;
            	$response["error_msg"]	= $result;
                
            	echo json_encode($response);
            }
        } else {
            $response["error"] 		= TRUE;
            $response["error_msg"] 	= "An error occurred";
            
            echo json_encode($response);
        }
    }else{
            $response["error"] 		= TRUE;
            $response["error_msg"] 	= "An error occurred";
            
            echo json_encode($response);
    }
} else {
    include 'Oops.php';
}

?>