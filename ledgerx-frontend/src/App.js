
import React from 'react';
import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom';
import './App.css';
import CompanyList from './components/CompanyList';
import CustomerList from './components/CustomerList';
import AccountingList from './components/AccountingList';
import AssetsList from './components/AssetsList';
import Dashboard from './components/Dashboard';

function App() {
  return (
    <Router>
      <div className="App">
        <header className="App-header">
          <nav className="navbar">
            <div className="nav-brand">
              <h1>LedgerX ERP</h1>
            </div>
            <div className="nav-links">
              <Link to="/">Dashboard</Link>
              <Link to="/companies">Companies</Link>
              <Link to="/customers">Customers</Link>
              <Link to="/accounting">Accounting</Link>
              <Link to="/assets">Assets</Link>
            </div>
          </nav>
        </header>

        <main className="main-content">
          <Routes>
            <Route path="/" element={<Dashboard />} />
            <Route path="/companies" element={<CompanyList />} />
            <Route path="/customers" element={<CustomerList />} />
            <Route path="/accounting" element={<AccountingList />} />
            <Route path="/assets" element={<AssetsList />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;