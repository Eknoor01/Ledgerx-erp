// components/ModernDashboard.js
import React, { useState, useEffect } from 'react';
import axios from 'axios';

const ModernDashboard = () => {
  const [stats, setStats] = useState({
    companies: 0,
    customers: 0,
    transactions: 0,
    assets: 0,
    totalRevenue: 0,
    totalExpense: 0,
    netBalance: 0
  });
  const [recentTransactions, setRecentTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [darkMode, setDarkMode] = useState(false);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      setLoading(true);

      // Use relative URLs when proxy is configured
      const [companiesRes, customersRes, transactionsRes, assetsRes] = await Promise.all([
        axios.get('/api/companies'),
        axios.get('/api/customers'),
        axios.get('/api/accounting'),
        axios.get('/api/assets')
      ]);

      // Handle different response formats
      const companies = Array.isArray(companiesRes.data) ? companiesRes.data :
                       (companiesRes.data.content || []);
      const customers = Array.isArray(customersRes.data) ? customersRes.data : [];
      const transactions = Array.isArray(transactionsRes.data) ? transactionsRes.data : [];
      const assets = Array.isArray(assetsRes.data) ? assetsRes.data : [];

      // Calculate financial metrics
      const revenue = transactions
        .filter(t => t.transactionType === 'CREDIT')
        .reduce((sum, t) => sum + (t.amount || 0), 0);

      const expense = transactions
        .filter(t => t.transactionType === 'DEBIT')
        .reduce((sum, t) => sum + (t.amount || 0), 0);

      setStats({
        companies: companies.length,
        customers: customers.length,
        transactions: transactions.length,
        assets: assets.length,
        totalRevenue: revenue,
        totalExpense: expense,
        netBalance: revenue - expense
      });

      // Get recent transactions (last 5)
      const recent = transactions
        .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
        .slice(0, 5);
      setRecentTransactions(recent);

    } catch (error) {
      console.error('Error fetching dashboard data:', error);
    } finally {
      setLoading(false);
    }
  };

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD'
    }).format(amount);
  };

  const getTransactionStatusColor = (type) => {
    return type === 'CREDIT' ? '#10b981' : '#ef4444';
  };

  if (loading) {
    return (
      <div className="dashboard-loading">
        <div className="loading-spinner"></div>
        <p>Loading dashboard...</p>
      </div>
    );
  }

  return (
    <div className={`modern-dashboard ${darkMode ? 'dark' : 'light'}`}>
      {/* Header */}
      <div className="dashboard-header">
        <div>
          <h1>LedgerX Analytics</h1>
          <p>Welcome back! Here's what's happening with your business.</p>
        </div>
        <div className="header-controls">
          <button
            className="theme-toggle"
            onClick={() => setDarkMode(!darkMode)}
          >
            {darkMode ? '☀️' : '🌙'}
          </button>
          <button className="refresh-btn" onClick={fetchDashboardData}>
            🔄
          </button>
        </div>
      </div>

      {/* Key Metrics Cards */}
      <div className="metrics-grid">
        <div className="metric-card primary">
          <div className="metric-content">
            <div className="metric-header">
              <h3>Total Balance</h3>
              <span className="metric-icon">💰</span>
            </div>
            <div className="metric-value">
              {formatCurrency(stats.netBalance)}
            </div>
            <div className="metric-change positive">
              +5.4% from last month
            </div>
          </div>
          <div className="metric-actions">
            <button className="action-btn">Transfer</button>
            <button className="action-btn secondary">Top Up</button>
          </div>
        </div>

        <div className="metric-card">
          <div className="metric-header">
            <h3>Revenue</h3>
            <span className="metric-icon">📈</span>
          </div>
          <div className="metric-value revenue">
            {formatCurrency(stats.totalRevenue)}
          </div>
          <div className="metric-subtitle">This month's income</div>
        </div>

        <div className="metric-card">
          <div className="metric-header">
            <h3>Expenses</h3>
            <span className="metric-icon">📉</span>
          </div>
          <div className="metric-value expense">
            {formatCurrency(stats.totalExpense)}
          </div>
          <div className="metric-subtitle">This month's outgoing</div>
        </div>

        <div className="metric-card">
          <div className="metric-header">
            <h3>Transactions</h3>
            <span className="metric-icon">💳</span>
          </div>
          <div className="metric-value">
            {stats.transactions}
          </div>
          <div className="metric-subtitle">Total transactions</div>
        </div>
      </div>

      {/* Secondary Stats */}
      <div className="secondary-stats">
        <div className="stat-item">
          <div className="stat-icon">🏢</div>
          <div className="stat-info">
            <span className="stat-label">Companies</span>
            <span className="stat-value">{stats.companies}</span>
          </div>
        </div>

        <div className="stat-item">
          <div className="stat-icon">👥</div>
          <div className="stat-info">
            <span className="stat-label">Customers</span>
            <span className="stat-value">{stats.customers}</span>
          </div>
        </div>

        <div className="stat-item">
          <div className="stat-icon">📦</div>
          <div className="stat-info">
            <span className="stat-label">Assets</span>
            <span className="stat-value">{stats.assets}</span>
          </div>
        </div>
      </div>

      {/* Charts Section */}
      <div className="charts-section">
        <div className="chart-card">
          <h3>Revenue vs Expenses</h3>
          <div className="chart-placeholder">
            <div className="expense-chart">
              <div className="chart-segment revenue-segment"
                   style={{width: `${(stats.totalRevenue / (stats.totalRevenue + stats.totalExpense)) * 100}%`}}>
                <span>Revenue</span>
              </div>
              <div className="chart-segment expense-segment"
                   style={{width: `${(stats.totalExpense / (stats.totalRevenue + stats.totalExpense)) * 100}%`}}>
                <span>Expenses</span>
              </div>
            </div>
            <div className="chart-legend">
              <div className="legend-item">
                <div className="legend-color revenue"></div>
                <span>Revenue: {formatCurrency(stats.totalRevenue)}</span>
              </div>
              <div className="legend-item">
                <div className="legend-color expense"></div>
                <span>Expenses: {formatCurrency(stats.totalExpense)}</span>
              </div>
            </div>
          </div>
        </div>

        <div className="chart-card">
          <h3>Business Overview</h3>
          <div className="overview-stats">
            <div className="overview-item">
              <div className="overview-number">{stats.companies}</div>
              <div className="overview-label">Active Companies</div>
            </div>
            <div className="overview-item">
              <div className="overview-number">{stats.customers}</div>
              <div className="overview-label">Total Customers</div>
            </div>
            <div className="overview-item">
              <div className="overview-number">{stats.assets}</div>
              <div className="overview-label">Managed Assets</div>
            </div>
          </div>
        </div>
      </div>

      {/* Recent Transactions */}
      <div className="transactions-section">
        <div className="section-header">
          <h3>Recent Transactions</h3>
          <button className="view-all-btn">View All</button>
        </div>
        <div className="transactions-list">
          {recentTransactions.length > 0 ? (
            recentTransactions.map((transaction) => (
              <div key={transaction.id} className="transaction-item">
                <div className="transaction-icon"
                     style={{backgroundColor: getTransactionStatusColor(transaction.transactionType)}}>
                  {transaction.transactionType === 'CREDIT' ? '↗️' : '↙️'}
                </div>
                <div className="transaction-details">
                  <div className="transaction-name">{transaction.name}</div>
                  <div className="transaction-description">
                    {transaction.description || 'No description'}
                  </div>
                </div>
                <div className="transaction-amount"
                     style={{color: getTransactionStatusColor(transaction.transactionType)}}>
                  {transaction.transactionType === 'CREDIT' ? '+' : '-'}
                  {formatCurrency(Math.abs(transaction.amount))}
                </div>
                <div className="transaction-date">
                  {new Date(transaction.createdAt).toLocaleDateString()}
                </div>
              </div>
            ))
          ) : (
            <div className="empty-transactions">
              <p>No recent transactions found</p>
            </div>
          )}
        </div>
      </div>

      {/* Quick Actions */}
      <div className="quick-actions">
        <h3>Quick Actions</h3>
        <div className="actions-grid">
          <button className="action-card">
            <span className="action-icon">➕</span>
            <span>Add Transaction</span>
          </button>
          <button className="action-card">
            <span className="action-icon">🏢</span>
            <span>New Company</span>
          </button>
          <button className="action-card">
            <span className="action-icon">👤</span>
            <span>Add Customer</span>
          </button>
          <button className="action-card">
            <span className="action-icon">📦</span>
            <span>Register Asset</span>
          </button>
        </div>
      </div>
    </div>
  );
};

export default ModernDashboard;