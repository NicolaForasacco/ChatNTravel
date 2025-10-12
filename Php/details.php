<?php
if (isset($_POST['tag']) && $_POST['tag'] != '') {
    
    require_once 'db_handler.php';
    
    $tag 		= $_POST['tag'];
    $db 		= new DbHandler();
 
    $response 	= array("tag" => $tag, 
    					"error" => FALSE);
 
    if ($tag == 'updateDetails') {
    
        $idUser 		= $_POST['idUser'];
        $name 			= $_POST['name'];
        $image 			= $_POST['image'];
        $thumbnail 		= $_POST['thumbnail'];
        $description	= $_POST['description'];
        $contactsNum 	= $_POST['contactsNum'];
        $job 			= $_POST['job'];
        $byear 			= $_POST['byear'];
        $visited 		= $_POST['visited'];
        $country 		= $_POST['country'];
        
        $user			= 	$db->updateDetails($idUser,
                                  				$name,
                                  				$country,
                                  				$image,
                                  				$thumbnail,
                                  				$description,
                                               	$job,
                                  				$byear,
                                  				$visited);
        if ($user != false) {
            $user["error"] = FALSE;
            
            echo json_encode($user);
        } else {
            $response["error"] 		= TRUE;
            $response["error_msg"]	= "Error in updating details";
            
            echo json_encode($response);
        }
    }else if($tag == 'getUserDetails'){
    
        $idUser = $_POST['idUser'];
        $user 	= $db->getUserById($idUser);
        
        if ($user != false) {
            $user["error"] = FALSE;
            
            echo json_encode($user);
        } else {
            $response["error"] 		= TRUE;
            $response["error_msg"] 	= "Error in obtaining details";
            
            echo json_encode($response);
        }
    }else if($tag == 'getUserImage'){
    
            $idUser = $_POST['idUser'];
            $user 	= $db->getImageByUserId($idUser);
            
            if ($user != false) {
                $user["error"] = FALSE;
                echo json_encode($user);
        	} else {
                $response["error"] 		= TRUE;
                $response["error_msg"]	= "Error in fetching image";
                
                echo json_encode($response);
        	}
    }else if($tag == 'updateGcmRegId'){
    
            $idUser 	= $_POST['idUser'];
            $gcmregid 	= $_POST['gcmregid'];
            
            $result = $db->updateGcmId($idUser, $gcmregid);
            
    		if ($result != false) {
                $response["error"] = FALSE;
                echo json_encode($response);
        	} else {
                $response["error"] 		= TRUE;
                $response["error_msg"] 	= "Error in updating gcm";
                
                echo json_encode($response);
        	}
    }else{
            $response["error"] 		= TRUE;
            $response["error_msg"] 	= "Error in obtaining details";
            
            echo json_encode($response);
    }
} else {
    include 'Oops.php';
}

?>