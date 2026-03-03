<?php
 
// DB table to use
$table = 'companies';
 
// Table's primary key
$primaryKey = 'id';

$columns = array(
    array( 'db' => 'id', 'dt' => 0 ),
    array( 'db' => 'name', 'dt' => 1 ),
    array( 'db' => 'phone', 'dt' => 2 ),
    array( 'db' => 'email', 'dt' => 3 ),
    array( 
        'db' => 'url', 
        'dt' => 4, 
        'formatter' => function( $d, $row ) {
            return "<a href='".$d."'>".$d."</a>";
        }
    ),
    array( 
        'db' => 'userId', 
        'dt' => 5,
        'formatter' => function( $d, $row ) {
            if (is_null($d)) {
                return "<p>Approved</p>";                
            } else {
                return "<a href='approve_company.php?company_id=".$row['id']."'><p style='color:blue;' ><u>Approve</u></p></a>";
            }
        }
    ),
    array( 'db' => 'id', 'dt' => 6, 'formatter' => function ( $d, $row ) {
            return "<div>
                        <a href='edit_company.php?company_id=".$row['id']."'><p style='color:blue;' ><u>Edit</u></p></a>
                        <a href='delete_company.php?company_id=".$row['id']."'><p style='color:red;' ><u>Delete</u></p></a>
                    </div>";
        } 
    )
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