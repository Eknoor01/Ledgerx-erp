// components/AccountingList.js
import React, { useState, useEffect } from 'react';
import axios from 'axios';

const AccountingList = () => {
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [editingTransaction, setEditingTransaction] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [typeFilter, setTypeFilter] = useState('');
  const [customerFilter, setCustomerFilter] = useState('');
  const [companyFilter, setCompanyFilter] = useState('');
  const [pagination, setPagination] = useState({
    page: 0,
    size: 10,
    sortBy: 'id',
    sortDir: 'asc'
  });
  const [formData, setFormData] = useState({
    name: '',
    amount: '',
    transactionType: 'DEBIT',
    description: '',
    customerId: '',
    companyId: ''
  });
const API_BASE = '/api/accounting';

  useEffect(() => {
    fetchTransactions();
  }, [pagination]);

  const fetchTransactions = async () => {
    try {
      setLoading(true);
      const response = await axios.get(API_BASE);
      setTransactions(Array.isArray(response.data) ? response.data : response.data.content || []);
      setError('');
    } catch (err) {
      setError('Failed to fetch accounting records. Make sure the accounting service is running.');
      console.error('Error fetching transactions:', err);
    } finally {
      setLoading(false);
    }
  };

  const fetchPaginatedTransactions = async () => {
    try {
      setLoading(true);
      const response = await axios.get(`${API_BASE}/paginated`, {
        params: pagination
      });
      setTransactions(response.data.content || []);
      setError('');
    } catch (err) {
      setError('Failed to fetch paginated transactions');
      console.error('Error fetching paginated transactions:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        ...formData,
        amount: parseFloat(formData.amount),
        customerId: parseInt(formData.customerId) || null,
        companyId: parseInt(formData.companyId) || null
      };

      if (editingTransaction) {
        await axios.put(`${API_BASE}/${editingTransaction.id}`, payload);
      } else {
        await axios.post(API_BASE, payload);
      }

      setShowForm(false);
      setEditingTransaction(null);
      resetForm();
      fetchTransactions();
      setError('');
    } catch (err) {
      setError(`Failed to ${editingTransaction ? 'update' : 'create'} transaction`);
      console.error('Error saving transaction:', err);
    }
  };

  const handleInputChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const resetForm = () => {
    setFormData({
      name: '',
      amount: '',
      transactionType: 'DEBIT',
      description: '',
      customerId: '',
      companyId: ''
    });
  };

  const startEdit = (transaction) => {
    setEditingTransaction(transaction);
    setFormData({
      name: transaction.name,
      amount: transaction.amount.toString(),
      transactionType: transaction.transactionType,
      description: transaction.description || '',
      customerId: transaction.customerId?.toString() || '',
      companyId: transaction.companyId?.toString() || ''
    });
    setShowForm(true);
  };

  const cancelEdit = () => {
    setEditingTransaction(null);
    setShowForm(false);
    resetForm();
  };

  const deleteTransaction = async (id) => {
    if (window.confirm('Are you sure you want to delete this transaction?')) {
      try {
        await axios.delete(`${API_BASE}/${id}`);
        fetchTransactions();
        setError('');
      } catch (err) {
        setError('Failed to delete transaction');
        console.error('Error deleting transaction:', err);
      }
    }
  };

  const searchByName = async () => {
    if (!searchTerm) {
      fetchTransactions();
      return;
    }
    try {
      const response = await axios.get(`${API_BASE}/search?name=${searchTerm}`);
      setTransactions(response.data);
      setError('');
    } catch (err) {
      setError('Failed to search transactions');
    }
  };

  const filterByType = async () => {
    if (!typeFilter) {
      fetchTransactions();
      return;
    }
    try {
      const response = await axios.get(`${API_BASE}/type/${typeFilter}`);
      setTransactions(response.data);
      setError('');
    } catch (err) {
      setError('Failed to filter transactions');
    }
  };

  const filterByCustomer = async () => {
    if (!customerFilter) {
      fetchTransactions();
      return;
    }
    try {
      const response = await axios.get(`${API_BASE}/customer/${customerFilter}`);
      setTransactions(response.data);
      setError('');
    } catch (err) {
      setError('Failed to filter by customer');
    }
  };

  const filterByCompany = async () => {
    if (!companyFilter) {
      fetchTransactions();
      return;
    }
    try {
      const response = await axios.get(`${API_BASE}/company/${companyFilter}`);
      setTransactions(response.data);
      setError('');
    } catch (err) {
      setError('Failed to filter by company');
    }
  };

  const getTotalByCustomerAndType = async (customerId, transactionType) => {
    try {
      const response = await axios.get(`${API_BASE}/total/customer/${customerId}/type/${transactionType}`);
      alert(`Total ${transactionType} for customer ${customerId}: $${response.data.total}`);
    } catch (err) {
      setError('Failed to get total');
    }
  };

  const getTransactionsByDateRange = async () => {
    const startDate = document.getElementById('startDate').value;
    const endDate = document.getElementById('endDate').value;

    if (!startDate || !endDate) {
      alert('Please select both start and end dates');
      return;
    }

    try {
      const response = await axios.get(`${API_BASE}/date-range`, {
        params: {
          startDate: startDate + 'T00:00:00',
          endDate: endDate + 'T23:59:59'
        }
      });
      setTransactions(response.data);
      setError('');
    } catch (err) {
      setError('Failed to filter by date range');
    }
  };

  const testCircuitBreaker = async (recordId) => {
    try {
      const response = await axios.get(`${API_BASE}/test/circuit-breaker/${recordId}`);
      console.log('Circuit breaker test result:', response.data);
      alert('Circuit breaker test completed. Check console for details.');
    } catch (err) {
      setError('Circuit breaker test failed');
    }
  };

  const getFullDetails = async (recordId) => {
    try {
      const response = await axios.get(`${API_BASE}/${recordId}/full-details`);
      console.log('Full details:', response.data);
      alert('Full details retrieved. Check console for complete information.');
    } catch (err) {
      setError('Failed to get full details');
    }
  };

  // Calculate totals
  const totals = transactions.reduce(
    (acc, transaction) => {
      if (transaction.transactionType === 'DEBIT') {
        acc.totalDebits += transaction.amount;
      } else {
        acc.totalCredits += transaction.amount;
      }
      return acc;
    },
    { totalDebits: 0, totalCredits: 0 }
  );

  const netBalance = totals.totalCredits - totals.totalDebits;

  if (loading) return <div className="loading">Loading transactions...</div>;

  return (
    <div className="accounting-list">
      <div className="page-header">
        <h1>Accounting Management</h1>
        <button
          className="btn-primary"
          onClick={() => setShowForm(!showForm)}
        >
          {showForm ? 'Cancel' : 'Add New Transaction'}
        </button>
      </div>

      {error && <div className="error-message">{error}</div>}

      {/* Search and Filter Section */}
      <div className="search-container">
        <input
          type="text"
          placeholder="Search by name..."
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
        />
        <button onClick={searchByName} className="btn-secondary">Search</button>

        <select value={typeFilter} onChange={(e) => setTypeFilter(e.target.value)}>
          <option value="">All Types</option>
          <option value="DEBIT">DEBIT</option>
          <option value="CREDIT">CREDIT</option>
        </select>
        <button onClick={filterByType} className="btn-secondary">Filter Type</button>

        <input
          type="number"
          placeholder="Customer ID"
          value={customerFilter}
          onChange={(e) => setCustomerFilter(e.target.value)}
        />
        <button onClick={filterByCustomer} className="btn-secondary">Filter Customer</button>

        <input
          type="number"
          placeholder="Company ID"
          value={companyFilter}
          onChange={(e) => setCompanyFilter(e.target.value)}
        />
        <button onClick={filterByCompany} className="btn-secondary">Filter Company</button>

        <button onClick={fetchTransactions} className="btn-secondary">Show All</button>
      </div>

      {/* Date Range Filter */}
      <div className="search-container">
        <input type="date" id="startDate" />
        <input type="date" id="endDate" />
        <button onClick={getTransactionsByDateRange} className="btn-secondary">
          Filter by Date Range
        </button>
        <button onClick={fetchPaginatedTransactions} className="btn-secondary">
          Load Paginated
        </button>
      </div>

      {/* Add/Edit Transaction Form */}
      {showForm && (
        <div className="form-container">
          <h2>{editingTransaction ? 'Edit Transaction' : 'Add New Transaction'}</h2>
          <form onSubmit={handleSubmit} className="accounting-form">
            <div className="form-grid">
              <input
                name="name"
                placeholder="Transaction Name *"
                value={formData.name}
                onChange={handleInputChange}
                required
              />
              <input
                name="amount"
                type="number"
                step="0.01"
                placeholder="Amount *"
                value={formData.amount}
                onChange={handleInputChange}
                required
              />
              <select
                name="transactionType"
                value={formData.transactionType}
                onChange={handleInputChange}
                required
              >
                <option value="DEBIT">DEBIT</option>
                <option value="CREDIT">CREDIT</option>
              </select>
              <input
                name="customerId"
                type="number"
                placeholder="Customer ID"
                value={formData.customerId}
                onChange={handleInputChange}
              />
              <input
                name="companyId"
                type="number"
                placeholder="Company ID"
                value={formData.companyId}
                onChange={handleInputChange}
              />
              <textarea
                name="description"
                placeholder="Description"
                value={formData.description}
                onChange={handleInputChange}
                rows="3"
              />
            </div>
            <div className="form-actions">
              <button type="submit" className="btn-success">
                {editingTransaction ? 'Update Transaction' : 'Create Transaction'}
              </button>
              <button type="button" className="btn-secondary" onClick={cancelEdit}>
                Cancel
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Transactions Table */}
      <div className="table-container">
        <table className="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Amount</th>
              <th>Type</th>
              <th>Description</th>
              <th>Customer ID</th>
              <th>Company ID</th>
              <th>Created At</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {transactions.map((transaction) => (
              <tr key={transaction.id}>
                <td>{transaction.id}</td>
                <td>{transaction.name}</td>
                <td>
                  <span className={`amount ${transaction.transactionType.toLowerCase()}`}>
                    ${transaction.amount?.toFixed(2)}
                  </span>
                </td>
                <td>
                  <span className={`type-badge ${transaction.transactionType.toLowerCase()}`}>
                    {transaction.transactionType}
                  </span>
                </td>
                <td>{transaction.description || 'N/A'}</td>
                <td>
                  <span
                    className="clickable-id"
                    onClick={() => getTotalByCustomerAndType(transaction.customerId, transaction.transactionType)}
                    title="Click to get total for this customer and type"
                  >
                    {transaction.customerId}
                  </span>
                </td>
                <td>{transaction.companyId}</td>
                <td>{transaction.createdAt ? new Date(transaction.createdAt).toLocaleDateString() : 'N/A'}</td>
                <td>
                  <div className="action-buttons">
                    <button
                      className="btn-primary btn-small"
                      onClick={() => startEdit(transaction)}
                    >
                      Edit
                    </button>
                    <button
                      className="btn-info btn-small"
                      onClick={() => getFullDetails(transaction.id)}
                      title="Get full details with customer and company info"
                    >
                      Details
                    </button>
                    <button
                      className="btn-warning btn-small"
                      onClick={() => testCircuitBreaker(transaction.id)}
                      title="Test circuit breaker functionality"
                    >
                      Test CB
                    </button>
                    <button
                      className="btn-danger btn-small"
                      onClick={() => deleteTransaction(transaction.id)}
                    >
                      Delete
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>

        {transactions.length === 0 && !loading && (
          <div className="empty-state">
            <p>No transactions found. Add your first transaction to get started!</p>
          </div>
        )}
      </div>

      {/* Summary Section */}
      <div className="summary-section">
        <h3>Financial Summary</h3>
        <div className="summary-cards">
          <div className="summary-card">
            <h4>Total Debits</h4>
            <div className="summary-amount debit">
              ${totals.totalDebits.toFixed(2)}
            </div>
            <div className="summary-count">
              {transactions.filter(t => t.transactionType === 'DEBIT').length} transactions
            </div>
          </div>
          <div className="summary-card">
            <h4>Total Credits</h4>
            <div className="summary-amount credit">
              ${totals.totalCredits.toFixed(2)}
            </div>
            <div className="summary-count">
              {transactions.filter(t => t.transactionType === 'CREDIT').length} transactions
            </div>
          </div>
          <div className="summary-card">
            <h4>Net Balance</h4>
            <div className={`summary-amount ${netBalance >= 0 ? 'credit' : 'debit'}`}>
              ${netBalance.toFixed(2)}
            </div>
            <div className="summary-count">
              {netBalance >= 0 ? 'Positive' : 'Negative'} balance
            </div>
          </div>
          <div className="summary-card">
            <h4>Total Transactions</h4>
            <div className="summary-amount">
              {transactions.length}
            </div>
            <div className="summary-count">
              All time records
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AccountingList;