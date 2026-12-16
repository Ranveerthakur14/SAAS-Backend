# DATABASE DESIGN

## 1. Database
MY SQL

## 2. Database Purpose
The database stores users, businesses, gym members, membership plans, SaaS subscriptions and payment-related information.

## 3. Main Tables

### 1. users
Stores all platform users.

| Column | Type | Description |
|---|---|---|
| id | BIGINT PK | Unique user ID |
| name | VARCHAR(100) | User name |
| phone | VARCHAR(15) | Phone number |
| email | VARCHAR(150) | Email |
| password | VARCHAR(255) | Hashed password |
| role | VARCHAR(30) | User role |
| created_at | TIMESTAMP | Creation date |

### 2. businesses
Stores registered gym businesses.

| Column | Type | Description |
|---|---|---|
| id | BIGINT PK | Business ID |
| name | VARCHAR(150) | Gym name |
| owner_id | BIGINT FK | Business owner |
| category_id | BIGINT FK | Business category |
| phone | VARCHAR(15) | Contact |
| address | TEXT | Gym address |
| status | VARCHAR(30) | Business status |
| created_at | TIMESTAMP | Creation date |

### 3. categories
Stores business categories.

| Column | Type | Description |
|---|---|---|
| id | BIGINT PK | Category ID |
| name | VARCHAR(100) | Category name |
| description | TEXT | Description |

### 4. plans
Stores SaaS subscription plans.

| Column | Type | Description |
|---|---|---|
| id | BIGINT PK | Plan ID |
| name | VARCHAR(100) | Plan name |
| price | DECIMAL(10,2) | Plan price |
| duration_days | INT | Validity |
| member_limit | INT | Member limit |
| status | VARCHAR(30) | Plan status |

### 5. subscriptions
Stores business subscriptions.

| Column | Type | Description |
|---|---|---|
| id | BIGINT PK | Subscription ID |
| business_id | BIGINT FK | Business |
| plan_id | BIGINT FK | SaaS plan |
| start_date | DATE | Start date |
| end_date | DATE | Expiry date |
| status | VARCHAR(30) | Subscription status |

### 6. gym_plans
Stores gym membership plans.

| Column | Type | Description |
|---|---|---|
| id | BIGINT PK | Gym plan ID |
| business_id | BIGINT FK | Gym business |
| name | VARCHAR(100) | Membership name |
| price | DECIMAL(10,2) | Membership price |
| duration_days | INT | Duration |
| status | VARCHAR(30) | Plan status |

### 7. gym_members
Stores gym members.

| Column | Type | Description |
|---|---|---|
| id | BIGINT PK | Member ID |
| business_id | BIGINT FK | Gym business |
| gym_plan_id | BIGINT FK | Membership plan |
| name | VARCHAR(100) | Member name |
| phone | VARCHAR(15) | Contact |
| email | VARCHAR(150) | Email |
| start_date | DATE | Membership start |
| end_date | DATE | Membership end |
| status | VARCHAR(30) | Member status |

## 4. Main Relationships

- One user can own a business.
- One category can contain multiple businesses.
- One business can have multiple subscriptions over time.
- One SaaS plan can be assigned to multiple businesses.
- One business can create multiple gym plans.
- One business can have multiple gym members.
- One gym plan can be assigned to multiple gym members.

## 5. Database Rules

- Every business must have a unique ID.
- Every gym member must belong to a business.
- Every gym plan must belong to a business.
- Passwords must be stored in hashed form.
- Foreign keys must maintain data integrity.
- Tenant-specific records must be filtered by business_id.
- Use database transactions for related multi-step operations.

## 6. Future Tables

- payments
- staff_permissions
- attendance
- member_payments
- audit_logs
- refresh_tokens

Note: This is the proposed initial schema. Final columns,
constraints, indexes and relationships must match the actual
JPA entities and migration scripts.