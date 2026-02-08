// components/CompanyList.js
import React, { useState, useEffect } from 'react';
import axios from 'axios';

const CompanyList = () => {
  const [companies, setCompanies] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({
    companyCode: '',
    companyName: '',
    description: '',
    industry: '',
    email: '',
    phone: '',
    address: '',
    city: '',
    state: '',
    country: '',
    zipCode: '',
    status: 'ACTIVE'
  });

  const API_BASE = '/api/companies';

  useEffect(() => {
    fetchCompanies();
  }, []);

  const fetchCompanies = async () => {
    try {
      setLoading(true);
      const response = await axios.get(API_BASE);
      // Handle both array and paginated response
      const companiesData = Array.isArray(response.data) ? response.data : response.data.content || [];
      setCompanies(companiesData);
      setError('');
    } catch (err) {
      setError('Failed to fetch companies. Make sure the company service is running.');
      console.error('Error fetching companies:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      await axios.post(API_BASE, formData);
      setShowForm(false);
      setFormData({
        companyCode: '',
        companyName: '',
        industry: '',
        email: '',
        phone: '',
        address: '',
        city: '',
        state: '',
        country: '',
        zipCode: ''
      });
      fetchCompanies();
    } catch (err) {
      setError('Failed to create company');
      console.error('Error creating company:', err);
    }
  };

  const handleInputChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const deleteCompany = async (id) => {
    if (window.confirm('Are you sure you want to delete this company?')) {
      try {
        await axios.delete(`${API_BASE}/${id}`);
        fetchCompanies();
      } catch (err) {
        setError('Failed to delete company');
        console.error('Error deleting company:', err);
      }
    }
  };

  if (loading) return <div className="loading">Loading companies...</div>;

  return (
    <div className="company-list">
      <div className="page-header">
        <h1>Company Management</h1>
        <button
          className="btn-primary"
          onClick={() => setShowForm(!showForm)}
        >
          {showForm ? 'Cancel' : 'Add New Company'}
        </button>
      </div>

      {error && <div className="error-message">{error}</div>}

      {/* Add Company Form */}
      {showForm && (
        <div className="form-container">
          <h2>Add New Company</h2>
          <form onSubmit={handleSubmit} className="company-form">
            <div className="form-grid">
              <input
                name="companyCode"
                placeholder="Company Code *"
                value={formData.companyCode}
                onChange={handleInputChange}
                required
              />
              <input
                name="companyName"
                placeholder="Company Name *"
                value={formData.companyName}
                onChange={handleInputChange}
                required
              />
              <input
                name="industry"
                placeholder="Industry"
                value={formData.industry}
                onChange={handleInputChange}
              />
              <input
                name="email"
                type="email"
                placeholder="Email"
                value={formData.email}
                onChange={handleInputChange}
              />
              <input
                name="phone"
                placeholder="Phone"
                value={formData.phone}
                onChange={handleInputChange}
              />
              <input
                name="address"
                placeholder="Address"
                value={formData.address}
                onChange={handleInputChange}
              />
              <input
                name="city"
                placeholder="City"
                value={formData.city}
                onChange={handleInputChange}
              />
              <input
                name="state"
                placeholder="State"
                value={formData.state}
                onChange={handleInputChange}
              />
              <input
                name="country"
                placeholder="Country"
                value={formData.country}
                onChange={handleInputChange}
              />
              <input
                name="zipCode"
                placeholder="Zip Code"
                value={formData.zipCode}
                onChange={handleInputChange}
              />
            </div>
            <div className="form-actions">
              <button type="submit" className="btn-success">Create Company</button>
              <button type="button" className="btn-secondary" onClick={() => setShowForm(false)}>
                Cancel
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Companies Table */}
      <div className="table-container">
        <table className="data-table">
          <thead>
            <tr>
              <th>Code</th>
              <th>Company Name</th>
              <th>Industry</th>
              <th>Email</th>
              <th>Phone</th>
              <th>City</th>
              <th>Status</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {companies.map((company) => (
              <tr key={company.id}>
                <td>{company.companyCode}</td>
                <td>{company.companyName}</td>
                <td>{company.industry}</td>
                <td>{company.email}</td>
                <td>{company.phone}</td>
                <td>{company.city}</td>
                <td>
                  <span className={`status-badge ${company.status?.toLowerCase() || 'active'}`}>
                    {company.status || 'ACTIVE'}
                  </span>
                </td>
                <td>
                  <button
                    className="btn-danger btn-small"
                    onClick={() => deleteCompany(company.id)}
                  >
                    Delete
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>

        {companies.length === 0 && !loading && (
          <div className="empty-state">
            <p>No companies found. Add your first company to get started!</p>
          </div>
        )}
      </div>
    </div>
  );
};

export default CompanyList;