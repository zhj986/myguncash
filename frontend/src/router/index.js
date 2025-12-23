import { createRouter, createWebHistory } from 'vue-router'
import Company from '../views/Company.vue'
import Accounts from '../views/Accounts.vue'
import JournalEntries from '../views/JournalEntries.vue'
import Suppliers from '../views/Suppliers.vue'
import PurchaseOrders from '../views/PurchaseOrders.vue'
import Customers from '../views/Customers.vue'
import SalesInvoices from '../views/SalesInvoices.vue'
import Employees from '../views/Employees.vue'
import Expenses from '../views/Expenses.vue'
import Jobs from '../views/Jobs.vue'
import Reports from '../views/Reports.vue'

const routes = [
  {
    path: '/',
    redirect: '/company'
  },
  {
    path: '/company',
    name: 'Company',
    component: Company
  },
  {
    path: '/accounts',
    name: 'Accounts',
    component: Accounts
  },
  {
    path: '/journal-entries',
    name: 'JournalEntries',
    component: JournalEntries
  },
  {
    path: '/suppliers',
    name: 'Suppliers',
    component: Suppliers
  },
  {
    path: '/purchase-orders',
    name: 'PurchaseOrders',
    component: PurchaseOrders
  },
  {
    path: '/customers',
    name: 'Customers',
    component: Customers
  },
  {
    path: '/sales-invoices',
    name: 'SalesInvoices',
    component: SalesInvoices
  },
  {
    path: '/employees',
    name: 'Employees',
    component: Employees
  },
  {
    path: '/expenses',
    name: 'Expenses',
    component: Expenses
  },
  {
    path: '/jobs',
    name: 'Jobs',
    component: Jobs
  },
  {
    path: '/reports',
    name: 'Reports',
    component: Reports
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router

