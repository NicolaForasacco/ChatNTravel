<?php
    
if (isset($_POST['tag']) && $_POST['tag'] != '') {
    
    require_once 'db_handler.php';
    
    $tag 		= $_POST['tag'];
    $db 		= new DbHandler();
    $response	= array("tag" => $tag,
    					"error" => FALSE);
 
    if ($tag == 'login') {
    
        $email	= $_POST['email'];
        $pwd 	= $_POST['pwd'];
        
        $user 	= $db->checkPassword($pwd, $email);
                               
        if ($user != false) {
            $response["error"]	= FALSE;
            $response['user'] 	= $user;
            
            echo json_encode($response);
        } else {
            $response["error"] 		= TRUE;
            $response["error_msg"]	= "Error in adding user";
            
            echo json_encode($response);
        }
    }
} else {
    include 'Oops.php';
}

?>