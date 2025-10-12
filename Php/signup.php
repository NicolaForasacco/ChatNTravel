<?php
    
if (isset($_POST['tag']) && $_POST['tag'] != '') {
    
    require_once 'db_handler.php';
    
    $tag 		= $_POST['tag'];
    $db 		= new DbHandler();
    $response	= array("tag" => $tag, 
    					"error" => FALSE);
 
    if ($tag == 'signup') {
    
        $name 	= $_POST['name'];
        $email	= $_POST['email'];
        $pwd 	= $_POST['pwd'];
        
        $user 	= $db->createUser($name,
                               		$email,
                               		$pwd);
                               
        if ($user['error'] != true) {
        
        
            echo json_encode($user);
        } else {
            $response["error"] 		= TRUE;
            $response["error_msg"] 	= "Error while signing up";
            
            echo json_encode($response);
        }
    }elseif($tag == 'deleteUser'){
    
        $idUser = $_POST['idUser'];
        $result = $db->deleteUser($idUser);
        
        if($result){
        	$response["error"] 		= FALSE;
            
            echo json_encode($response);
        }else{
            $response["error"] 		= TRUE;
            $response["error_msg"] 	= "Error in deleting acount";
            
            echo json_encode($response);
        }
    }
} else {
    include 'Oops.php';
}

?>