# 🎯 Quick Reference - All React Pages

## 📋 URL Structure

### 🏥 Hospital Portal
```
/hospital/dashboard          → Dashboard with stats
/hospital/inventory          → Blood inventory management  ✅ WORKING
/hospital/donors             → Registered donors list      ✅ WORKING
/hospital/blood-requests     → Blood request management
/hospital/campaigns          → Create & manage campaigns
/hospital/events             → Event management
/hospital/donation-history   → Donation records
/hospital/leaderboard        → Top donors ranking
/hospital/find-blood         → Search blood donors
/hospital/connected          → Connected users
/hospital/donor-registration → Register new donor
/hospital/make-request       → Create blood request
/hospital/messenger          → Chat system
/hospital/newsfeed           → Social feed
/hospital/profile            → Hospital profile
```

### 👤 User Portal
```
/user/dashboard             → User dashboard
/user/newsfeed              → Social feed
/user/profile               → User profile
/user/donor-registration    → Become a donor
/user/donations             → My donation history
/user/blood-requests        → My blood requests
/user/make-request          → Request blood
/user/find-blood            → Find donors
/user/friends               → Friend list
/user/organizations         → Joined organizations
/user/campaigns             → Available campaigns
/user/leaderboard           → Top donors
/user/messenger             → Messages
/user/notifications         → Notifications
/user/settings              → Account settings
/user/feedback              → Send feedback
/user/help                  → Help & support
```

### 🔐 Admin Portal
```
/admin/dashboard            → Admin dashboard
/admin/users                → Manage all users
/admin/donors               → Manage donors
/admin/hospitals            → Manage hospitals
/admin/organizations        → Manage organizations
/admin/blood-requests       → All blood requests
/admin/campaigns            → All campaigns
/admin/events               → All events
/admin/newsfeed             → Newsfeed moderation
/admin/activity-log         → System activity log
/admin/reports              → Reports & analytics
```

### 🏢 Organization Portal
```
/org/dashboard              → Organization dashboard
/org/newsfeed               → Social feed
/org/profile                → Organization profile
/org/members                → Member list
/org/volunteers             → Volunteer management
/org/donors                 → Registered donors
/org/blood-requests         → Blood requests
/org/campaigns              → Campaign management
/org/events                 → Event management
/org/find-blood             → Find donors
/org/connected              → Connected users
/org/messenger              → Messages
/org/analytics              → Analytics dashboard
/org/history                → Activity history
```

### 🌐 Public Pages
```
/                           → Home page                    ✅ WORKING
/login                      → Login form
/register                   → Registration form
/about                      → About us
/contact                    → Contact page
/forgot-password            → Password recovery
/reset-password             → Reset password
/privacy                    → Privacy policy
```

---

## 🚀 Quick Start Commands

```bash
# Start Backend (Terminal 1)
cd C:\Users\Hp\OneDrive\Desktop\LifeSaverBD.BMS
mvnw spring-boot:run

# Start Frontend (Terminal 2)
cd C:\Users\Hp\OneDrive\Desktop\LifeSaverBD.BMS\frontend
npm run dev

# Open Browser
http://localhost:5173
```

---

## 🎨 Working Pages

### ✅ Fully Functional:
1. **Home Page** (`/`) - Portal selection
2. **Hospital Dashboard** (`/hospital/dashboard`) - Stats & newsfeed
3. **Blood Inventory** (`/hospital/inventory`) - Full CRUD operations
4. **Hospital Donors** (`/hospital/donors`) - Donor list with filters

### 🚧 Template Ready (Need Implementation):
- All other 61 pages have routing & placeholder

---

## 📁 File Locations

### Components:
```
frontend/src/components/
├── shared/
│   ├── Loading.jsx
│   └── ErrorMessage.jsx
├── hospital/
│   ├── Dashboard.jsx
│   ├── Donors.jsx
│   └── [more pages]
├── Inventory.jsx (in root components/)
└── [other sections]
```

### Layouts:
```
frontend/src/layouts/
├── HospitalLayout.jsx  ✅
├── UserLayout.jsx      🚧
├── AdminLayout.jsx     🚧
└── OrgLayout.jsx       🚧
```

### Main Files:
```
frontend/src/
├── App.jsx          → Main routing
├── App.css          → Global styles
├── main.jsx         → Entry point
└── services/
    └── api.js       → API service
```

---

## 🔌 API Endpoints

### Hospital APIs:
```
GET  /api/hospital/stats              → Dashboard stats
GET  /api/hospital/newsfeed           → Newsfeed posts
GET  /api/hospital/inventory          → Blood inventory
PUT  /api/hospital/inventory/:id      → Update inventory
POST /api/hospital/inventory/:bg/add  → Add blood units
GET  /api/hospital/donors             → Donor list
```

### User APIs:
```
GET  /api/user/dashboard
GET  /api/user/profile
GET  /api/user/blood-requests
POST /api/user/donor-registration
```

### Admin APIs:
```
GET  /api/admin/users
GET  /api/admin/hospitals
GET  /api/admin/reports
```

### Organization APIs:
```
GET  /api/org/campaigns
GET  /api/org/events
GET  /api/org/analytics
```

---

## 🎯 Component Template

```jsx
import React, { useState, useEffect } from 'react';
import axios from 'axios';
import Loading from '../shared/Loading';
import ErrorMessage from '../shared/ErrorMessage';
import './YourPage.css';

const api = axios.create({
  baseURL: 'http://localhost:8080/api/[section]',
  withCredentials: true,
});

const YourPage = () => {
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      setLoading(true);
      const response = await api.get('/endpoint');
      setData(response.data);
      setError(null);
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to load');
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <Loading />;
  if (error) return <ErrorMessage message={error} onRetry={fetchData} />;

  return (
    <div className="your-page-container">
      <h1>Your Page Title</h1>
      {/* Your content */}
    </div>
  );
};

export default YourPage;
```

---

## 🎨 CSS Template

```css
.your-page-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 2rem;
}

.your-page-container h1 {
  font-size: 2.5rem;
  color: #1c1e21;
  margin-bottom: 2rem;
}

/* Add your styles */
```

---

## 📊 Page Status Legend

| Icon | Meaning |
|------|---------|
| ✅ | Complete & Working |
| 🚧 | Template Ready (Need Implementation) |
| ❌ | Not Started |
| 🔄 | In Progress |

---

## 💡 Tips

1. **Copy Working Pages**: Use Dashboard, Inventory, or Donors as reference
2. **Reuse Components**: Loading, ErrorMessage, etc.
3. **Follow Structure**: Keep consistent file organization
4. **API First**: Create backend API before frontend
5. **Test Locally**: Always test on localhost:5173

---

## 🐛 Common Issues

### CORS Error:
```java
// Add in WebConfig.java
.allowedOrigins("http://localhost:5173")
```

### 404 on API:
```javascript
// Check baseURL in axios
baseURL: 'http://localhost:8080/api/hospital'
```

### Component Not Found:
```jsx
// Check import path
import Component from './components/hospital/Component';
```

---

## 📱 Testing Pages

### Method 1: Direct URL
```
http://localhost:5173/hospital/inventory
```

### Method 2: Navigation
```
Home → Hospital Portal → Inventory
```

### Method 3: Sidebar
```
Click sidebar links (in HospitalLayout)
```

---

## 🎉 Summary

- **Total Pages**: 65+
- **Fully Working**: 4 pages
- **Template Ready**: 61 pages
- **Infrastructure**: 100% ✅
- **Time to Complete**: Can finish 1-2 pages per day

---

**এখন যেকোনো page সহজেই complete করতে পারবেন! শুধু template copy করে data fetch করলেই হবে!** 🚀
