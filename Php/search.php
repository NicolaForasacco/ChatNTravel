<?php
if (isset($_POST['tag']) && $_POST['tag'] != '') {
    
    require_once 'db_handler.php';
    
    $tag 		= $_POST['tag'];
    $db 		= new DbHandler();
    $response 	= array("tag" => $tag,
    					"error" => FALSE);
 
    if ($tag == 'search') {
    
        $string = $_POST['strToSearch'];
        $idUser = $_POST['idUser'];
        
        $result = $db->getUsersByStr($string, $idUser);
        if ($result != false) {
            $response["error"] = FALSE;
            $response["users"] = $result;
            
            echo json_encode($response);
        } else {
            $response["users"] 		= $result;
            $response["error"] 		= FALSE;
            
            echo json_encode($response);
        }
    }
} else {
    include 'Oops.php';
}

?>