// Test script to manually create backup stock for all medicines
const testBackupStockCreation = async () => {
    try {
        console.log('Testing backup stock creation...');
        
        // First, let's check what medicines exist
        const medicinesResponse = await fetch('http://localhost:8080/api/medicines', {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + localStorage.getItem('token') // Add your auth token if needed
            }
        });
        
        const medicinesData = await medicinesResponse.json();
        console.log('Medicines found:', medicinesData);
        
        // Now let's call the backup stock creation API
        const backupResponse = await fetch('http://localhost:8080/api/medicines/create-backup-stock-all', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + localStorage.getItem('token') // Add your auth token if needed
            }
        });
        
        const backupData = await backupResponse.json();
        console.log('Backup stock creation response:', backupData);
        
        // Finally, let's check the backup stock
        const stockResponse = await fetch('http://localhost:8080/api/pharmacy/stock-management/backup', {
            method: 'GET',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': 'Bearer ' + localStorage.getItem('token') // Add your auth token if needed
            }
        });
        
        const stockData = await stockResponse.json();
        console.log('Backup stock after creation:', stockData);
        
    } catch (error) {
        console.error('Error testing backup stock creation:', error);
    }
};

// Run the test
testBackupStockCreation();