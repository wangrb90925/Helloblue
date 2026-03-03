<?php
 
// DB table to use
$table = 'users';
 
// Table's primary key
$primaryKey = 'id';

$columns = array(
    array( 'db' => 'id', 'dt' => 0 ),
    array( 'db' => 'firstName', 'dt' => 1 ),
    array( 'db' => 'lastName', 'dt' => 2 ),
    array( 'db' => 'email', 'dt' => 3 ),
    array( 
        'db' => 'photo', 
        'dt' => 4,
        'formatter' => function( $d, $row ) {
            $url = "http://" . $_SERVER['SERVER_NAME'] . "/helloblue/uploads/".$d;
            return "<a href='".$url."'>
                        <img src='".$url."' width='50' height='50' />
                    </a>";
        }
    ),
    array(
        'db' => 'createdAt',
        'dt' => 5,
        'formatter' => function( $d, $row ) {
            return date( 'Y-m-d H:i:s', strtotime($d));
        }
    ),
);
 
// SQL server connection information
$sql_details = array(
    'user' => 'root',
    'pass' => '',
    'db'   => 'helloblue',
    'host' => 'localhost'
);

require( 'ssp.class.php' );
 
echo json_encode(
    SSP::simple( $_GET, $sql_details, $table, $primaryKey, $columns )
);