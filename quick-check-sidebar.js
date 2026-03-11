// Quick Sidebar Permission Check
// Copy and paste this entire script into your browser console (F12)

console.log('\n🔍 QUICK SIDEBAR PERMISSION CHECK\n');
console.log('='.repeat(60));

// Check 1: User Data
console.log('\n1️⃣ USER DATA:');
const user = JSON.parse(localStorage.getItem('user') || '{}');
console.log('   Username:', user.username || 'NOT FOUND');
console.log('   User ID:', user.id || 'NOT FOUND');
console.log('   Name:', `${user.firstName || ''} ${user.lastName || ''}`);
console.log('   Roles:', user.roles || []);

// Check 2: Role Analysis
console.log('\n2️⃣ ROLE ANALYSIS:');
const isAdmin = user.roles?.includes('ADMIN');
const isSuperAdmin = user.roles?.includes('SUPER_ADMIN');
const isDoctor = user.roles?.includes('DOCTOR');
const isNurse = user.roles?.includes('NURSE');

console.log('   Is ADMIN?', isAdmin ? '✅ YES' : '❌ NO');
console.log('   Is SUPER_ADMIN?', isSuperAdmin ? '✅ YES' : '❌ NO');
console.log('   Is DOCTOR?', isDoctor ? '✅ YES' : '❌ NO');
console.log('   Is NURSE?', isNurse ? '✅ YES' : '❌ NO');

// Check 3: Diagnosis
console.log('\n3️⃣ DIAGNOSIS:');
if (isAdmin) {
    console.log('   ⚠️  ISSUE FOUND: User has ADMIN role');
    console.log('   📌 ADMIN users see ALL sidebar items (by design)');
    console.log('   💡 SOLUTION: Create user in "Super Admin" menu with SUPER_ADMIN role');
} else if (!isSuperAdmin) {
    console.log('   ❌ ISSUE FOUND: User is not SUPER_ADMIN');
    console.log('   💡 SOLUTION: Create user in "Super Admin" menu');
} else {
    console.log('   ✅ Role is correct (SUPER_ADMIN)');
    console.log('   ⏭️  Next: Check permissions...');
}

// Check 4: Permissions (if SUPER_ADMIN)
if (isSuperAdmin) {
    console.log('\n4️⃣ CHECKING PERMISSIONS:');
    const token = localStorage.getItem('token');
    
    if (!token) {
        console.log('   ❌ No token found');
    } else {
        console.log('   ⏳ Fetching permissions from API...');
        
        fetch(`http://localhost:8080/api/admin/superadmin/${user.id}/permissions`, {
            headers: { 'Authorization': `Bearer ${token}` }
        })
        .then(r => r.json())
        .then(data => {
            console.log('\n   📡 API RESPONSE:');
            console.log('   Success:', data.success ? '✅' : '❌');
            console.log('   Permissions Count:', data.data?.length || 0);
            
            if (data.data && data.data.length > 0) {
                console.log('   Modules:', [...new Set(data.data.map(p => p.module))].join(', '));
                console.log('\n   📋 PERMISSIONS DETAIL:');
                data.data.forEach(p => {
                    console.log(`      - ${p.module} ${p.action} ${p.isActive ? '✅' : '❌'}`);
                });
                
                console.log('\n   ✅ Permissions loaded successfully!');
                console.log('   💡 If sidebar still shows all items:');
                console.log('      1. Hard refresh: Ctrl+Shift+R');
                console.log('      2. Logout and login again');
                console.log('      3. Clear cache and try again');
            } else {
                console.log('\n   ❌ ISSUE FOUND: No permissions assigned!');
                console.log('   💡 SOLUTION:');
                console.log('      1. Login as admin');
                console.log('      2. Go to "Super Admin" menu');
                console.log('      3. Edit this user and assign permissions');
                console.log('      4. Save and re-login');
            }
        })
        .catch(error => {
            console.log('\n   ❌ API ERROR:', error.message);
            console.log('   💡 Check if backend is running');
        });
    }
}

// Check 5: Expected Sidebar Items
console.log('\n5️⃣ EXPECTED SIDEBAR ITEMS:');
if (isAdmin) {
    console.log('   📌 ADMIN sees: ALL items (no filtering)');
} else if (isSuperAdmin) {
    console.log('   📌 SUPER_ADMIN with OPD permissions should see:');
    console.log('      ✅ OPD Visits');
    console.log('      ✅ Deletion Requests');
    console.log('   📌 Should NOT see:');
    console.log('      ❌ Patients (needs PATIENT permission)');
    console.log('      ❌ Appointments (needs APPOINTMENT permission)');
    console.log('      ❌ Doctors (needs DOCTOR permission)');
    console.log('      ❌ User Management (needs USER permission)');
    console.log('      ❌ Prescriptions (needs PRESCRIPTION permission)');
} else if (isDoctor) {
    console.log('   📌 DOCTOR sees: Dashboard, OPD Console, etc.');
} else {
    console.log('   📌 Other roles see items based on their role');
}

console.log('\n' + '='.repeat(60));
console.log('\n📖 For detailed solution, see: SIDEBAR_ISSUE_SOLUTION.md');
console.log('🔧 For interactive diagnostic, open: test-sidebar-permissions.html\n');
