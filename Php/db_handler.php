<?php
 
/**
 * Class to handle all db operations
 */
class DbHandler {
    private $conn;
 
    function __construct() {
        require_once 'db_connect.php';
        
        $db = new DbConnect();
        $this->conn = $db->connect();
    }
 
    // creating new user if not existed
    public function createUser($name, $email,$pwd) {
        $response = array();
 
        // First check if user already exist in db by checking his email
        if (!$this->isUserExists($email)) {
        
            // Inserting new record in users table
            $stmt = $this->conn->prepare("INSERT INTO users(name, 
                                                            email,
                                                            pwd) 
                                                            values(?, ?, ?)");
                                                            
            $stmt->bind_param("sss", $name, 
                                     $email,
                                     password_hash($pwd, PASSWORD_DEFAULT));
 
            $result = $stmt->execute();
            $stmt->close();
 
            if ($result) {
                // User successfully inserted
                $response["error"] = false;
                $response["user"] = $this->getUserByEmail($email);
            } else {
                // Failed to create user
                $response["error"] = true;
                $response["message"] = "Oops! An error occurred while registereing";
            }
        } else {
            // User with same email already existed in the db
            $response["error"] = true;
        }
 
        return $response;
    }
    
    public function deleteUser($idUser){
    	$stmt = $this->conn->prepare("DELETE FROM users 
                                      WHERE idUser = ?");
                                      
        $stmt->bind_param("i", $idUser);
        
        $result = $stmt->execute();
        $stmt->close();
        return $result;
    }
    
    public function checkPassword($pwd, $email){
    
        $user = $this->getUserByEmail($email);
        $stmt = $this->conn->prepare("SELECT pwd 
        							  FROM users 
                                      WHERE idUser = ?");
                                      
        $stmt->bind_param("i", $user['idUser']);
        if ($stmt->execute()) {
        
            $stmt->bind_result($hash);
            $stmt->fetch();
            $stmt->close();
            if(password_verify($pwd, $hash)){
                $user = $this->getUserById($user['idUser']);
                return $user;
          	}else{
                return FALSE;
            }
        } else {
            return FALSE;
        }
          
    }
    
    
    // Updating user details
    public function updateDetails($idUser, $name, $country, $image, $thumbnail, $description, $job, $byear, $visited){
        $response = array();
        
        // Updating user name
        $stmt = $this->conn->prepare("UPDATE users
        								SET name = ?,
                                      		country = ?,
                                            image = ?,
                                            thumbnail = ?,
                                            description = ?,
                                            job = ?,
                                            byear = ?,
                                            visited = ? 
                                      WHERE idUser = ?");
                                      
        $stmt->bind_param("ssssssisi",	$name,
        								$country,
                                        $image,
                                        $thumbnail,
                                        $description,
                                        $job,
                                        $byear,
                                        $visited,
                                        $idUser);
        $result = $stmt->execute();
        if($result){
        
          // idDetails column successfully updated
          $stmt->close();
          $user = $this->getUserById($idUser);
          return $user;
          
        }else{
          $stmt->close();
          return FALSE;
        }
      }
    // Udating user GCM registration ID
    public function updateGcmId($idUser, $gcmregid) {
        $response = array();
        
        $stmt = $this->conn->prepare("UPDATE users 
                                      SET gcmregid = NULL
                                      WHERE gcmregid = ?");
                                      
        $stmt->bind_param("s", $gcmregid);
        $stmt->execute();
        $stmt->close();
            
        $stmt = $this->conn->prepare("UPDATE users 
                                                  SET gcmregid = ? 
                                                  WHERE idUser = ?");

        $stmt->bind_param("si", $gcmregid, 
                          $idUser);

        if ($stmt->execute()) {
          $stmt->close();
          return TRUE;
        } else {
          $stmt->close();
          return false;
        }
    }
    
    public function getUserGcm($idUser){
        $stmt = $this->conn->prepare("SELECT gcmregid 
        							  FROM users 
                                      WHERE idUser = ?");
                                      
        $stmt->bind_param("i", $idUser);
        if ($stmt->execute()) {
        
            $stmt->bind_result($gcmregid);
            $stmt->fetch();
            $stmt->close();
            return $gcmregid;
        } else {
            return FALSE;
        }
    }
    
    // Fetching multiple users by user research string
    public function getUsersByStr($string, $idUser) {
    
    	$users = array();
        $strsToSearch = explode(" ", $string);
        $strNumber = count($strsToSearch);
        $tmpUsers = array();
        $tmpUsersId = array();
        
        foreach($strsToSearch as $string){
            if($string != ""){
                $stmt = $this->conn->prepare("SELECT idUser, 
                                                     name,
                                                     country,
                                                     byear,
                                                     thumbnail,
                                                     job 
                                                     FROM users
                                                     WHERE	(	name LIKE ? OR 
                                                     			country LIKE ? OR
                                                                job LIKE ?)");
                                                   
                $string = '%'.$string.'%';
                
                $stmt->bind_param("sss", $string, 
                                         $string, 
                                         $string);
                $stmt->execute();
                $result = $stmt->get_result();

                if($result){
                    while($user = $result->fetch_assoc()){

                          if( is_null($tmpUsersId[$user['idUser']]) && $user['idUser'] != $idUser){
                          
                              array_push($tmpUsers, $user);
                              $tmpUsersId[$user['idUser']] = TRUE;
                          }
                    }
                }
            }else{
                //se la stringa è vuota si diminuisce la variabile che conta il numero di stringhe
                $strNumber--;
            }
        }
        
        foreach($tmpUsers as $user) {
               $tmp = array();
               $counter = 0;
               
               for($i = 0; $i < count($strsToSearch); $i++){
                 if($strsToSearch[$i]!= ""){
                 
                   if(strpos(strtolower($user['name']), strtolower($strsToSearch[$i])) !== false || 
                          strpos(strtolower($user['country']), strtolower($strsToSearch[$i])) !== false ||
                          strpos(strtolower($user['job']), strtolower($strsToSearch[$i])) !== false 
                          ){

                          $counter++;
                       }
                 }
               }
                   
               if($counter >= $strNumber){   
                 
                 //Se l'utente ha tutte le caratteristiche cercate
                 $tmp["idUser"] = $user['idUser'];
                 $tmp["name"] = $user['name'];
                 $tmp["country"] = $user['country'];
                 $tmp["byear"] = $user['byear'];
                 $tmp["thumbnail"] = $user['thumbnail'];
                 $tmp["counter"] = $counter;
                 array_push($users, $tmp);
               }
        }
        return $users;
    }
    
    //Checking for duplicate user by email address
    private function isUserExists($email) {
        $stmt = $this->conn->prepare("SELECT idUser 
                                      FROM users 
                                      WHERE email = ?");
                                      
        $stmt->bind_param("s", $email);
        $stmt->execute();
        $stmt->store_result();
        $num_rows = $stmt->num_rows;
        $stmt->close();
        return $num_rows > 0;
    }
 
    // Fetching user by email
    public function getUserByEmail($email) {
        $stmt = $this->conn->prepare("SELECT idUser, 
                                             name, 
                                             email,
                                             gcmregid 
                                             FROM users 
                                             WHERE email = ?");
        $stmt->bind_param("s", $email);
        if ($stmt->execute()) {
        
            $stmt->bind_result($user_id, 
                               $name, 
                               $email, 
                               $gcmregid);
            $stmt->fetch();
            $user = array();
            $user["idUser"] = $user_id;
            $user["name"] = $name;
            $user["email"] = $email;
            $user["gcmregid"] = $gcmregid;
            
            $stmt->close();
            return $user;
        } else {
            return NULL;
        }
    }
    
    // Getting user by id
    public function getUserById($idUser) {
    
        // Preparing query
        $stmt = $this->conn->prepare("SELECT idUser, 
                                             name,
        								country,
                                        image,
                                        thumbnail,
                                        description,
                                        job,
                                        byear,
                                        visited
                                             FROM users 
                                             WHERE idUser = ?");
        $stmt->bind_param("i", $idUser);
        
        if ($stmt->execute()) {
            
            $stmt->bind_result(	$idUser,
            					$name,
                                $country,
                                $image,
                                $thumbnail,
                                $description,
                                $job,
                                $byear,
                                $visited);
            $stmt->fetch();
            $stmt->close();
            
            // Returning user array
            $user = array();
            $user["idUser"] = $idUser;
            $user["name"] = $name;
            $user["image"] = $image;
            $user["thumbnail"] = $thumbnail;
            $user["description"] = $description;
            $user["job"] = $job;
            $user["byear"] = $byear;
            $user["visited"] = $visited;
            $user["country"] = $country;
            
            return $user;
        } else {
            return FALSE;
        }
    }
    
    public function getImageByUserId($idUser){
    
        $stmt = $this->conn->prepare("SELECT image 
                                      FROM users  
                                      WHERE idUser = ?");
        $stmt->bind_param("i", $idUser);
        if ($stmt->execute()) {
            $stmt->bind_result($image);
            $stmt->fetch();
            $user = array();
            $user["idUser"] = $user_id;
            $user["image"] = $image;
            
            $stmt->close();
            return $user;
        } else {
            return FALSE;
        }
    }
}
 ?>