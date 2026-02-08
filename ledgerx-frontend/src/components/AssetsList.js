// components/AssetsList.js
import React, { useState, useEffect } from 'react';
import axios from 'axios';

const AssetsList = () => {
  const [assets, setAssets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [editingAsset, setEditingAsset] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [locationFilter, setLocationFilter] = useState('');
  const [formData, setFormData] = useState({
    name: '',
    location: '',
    description: ''
  });

  const API_BASE = '/api/assets';

  useEffect(() => {
    fetchAssets();
  }, []);

  const fetchAssets = async () => {
    try {
      setLoading(true);
      const response = await axios.get(API_BASE);
      setAssets(Array.isArray(response.data) ? response.data : response.data.content || []);
      setError('');
    } catch (err) {
      setError('Failed to fetch assets. Make sure the assets service is running.');
      console.error('Error fetching assets:', err);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingAsset) {
        await axios.put(`${API_BASE}/${editingAsset.id}`, formData);
      } else {
        await axios.post(API_BASE, formData);
      }
      setShowForm(false);
      setEditingAsset(null);
      resetForm();
      fetchAssets();
      setError('');
    } catch (err) {
      setError(`Failed to ${editingAsset ? 'update' : 'create'} asset`);
      console.error('Error saving asset:', err);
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
      location: '',
      description: ''
    });
  };

  const startEdit = (asset) => {
    setEditingAsset(asset);
    setFormData({
      name: asset.name,
      location: asset.location,
      description: asset.description || ''
    });
    setShowForm(true);
  };

  const cancelEdit = () => {
    setEditingAsset(null);
    setShowForm(false);
    resetForm();
  };

  const deleteAsset = async (id) => {
    if (window.confirm('Are you sure you want to delete this asset?')) {
      try {
        await axios.delete(`${API_BASE}/${id}`);
        fetchAssets();
        setError('');
      } catch (err) {
        setError('Failed to delete asset');
        console.error('Error deleting asset:', err);
      }
    }
  };

  const searchAssetsByName = async () => {
    if (!searchTerm) {
      fetchAssets();
      return;
    }
    try {
      const response = await axios.get(`${API_BASE}/search?name=${searchTerm}`);
      setAssets(response.data);
      setError('');
    } catch (err) {
      setError('Failed to search assets');
    }
  };

  const filterByLocation = async () => {
    if (!locationFilter) {
      fetchAssets();
      return;
    }
    try {
      const response = await axios.get(`${API_BASE}/location/${locationFilter}`);
      setAssets(response.data);
      setError('');
    } catch (err) {
      setError('Failed to filter assets by location');
    }
  };

  const getAssetCountByLocation = async (location) => {
    try {
      const response = await axios.get(`${API_BASE}/count/location/${location}`);
      alert(`Asset count in ${location}: ${response.data.count}`);
    } catch (err) {
      setError('Failed to get asset count');
    }
  };

  // Get unique locations for dropdown
  const uniqueLocations = [...new Set(assets.map(asset => asset.location))];

  if (loading) return <div className="loading">Loading assets...</div>;

  return (
    <div className="assets-list">
      <div className="page-header">
        <h1>Assets Management</h1>
        <button
          className="btn-primary"
          onClick={() => setShowForm(!showForm)}
        >
          {showForm ? 'Cancel' : 'Add New Asset'}
        </button>
      </div>

      {error && <div className="error-message">{error}</div>}

      {/* Search and Filter Section */}
      <div className="search-container">
        <input
          type="text"
          placeholder="Search assets by name..."
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
        />
        <button onClick={searchAssetsByName} className="btn-secondary">
          Search
        </button>

        <select
          value={locationFilter}
          onChange={(e) => setLocationFilter(e.target.value)}
        >
          <option value="">All Locations</option>
          {uniqueLocations.map(location => (
            <option key={location} value={location}>{location}</option>
          ))}
        </select>
        <button onClick={filterByLocation} className="btn-secondary">
          Filter by Location
        </button>

        <button onClick={fetchAssets} className="btn-secondary">
          Show All Assets
        </button>
      </div>

      {/* Add/Edit Asset Form */}
      {showForm && (
        <div className="form-container">
          <h2>{editingAsset ? 'Edit Asset' : 'Add New Asset'}</h2>
          <form onSubmit={handleSubmit} className="asset-form">
            <div className="form-grid">
              <input
                name="name"
                placeholder="Asset Name *"
                value={formData.name}
                onChange={handleInputChange}
                required
              />
              <input
                name="location"
                placeholder="Location *"
                value={formData.location}
                onChange={handleInputChange}
                required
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
                {editingAsset ? 'Update Asset' : 'Create Asset'}
              </button>
              <button type="button" className="btn-secondary" onClick={cancelEdit}>
                Cancel
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Assets Table */}
      <div className="table-container">
        <table className="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Location</th>
              <th>Description</th>
              <th>Created At</th>
              <th>Updated At</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {assets.map((asset) => (
              <tr key={asset.id}>
                <td>{asset.id}</td>
                <td>{asset.name}</td>
                <td>
                  <span
                    className="location-badge"
                    onClick={() => getAssetCountByLocation(asset.location)}
                    style={{ cursor: 'pointer' }}
                    title="Click to see count in this location"
                  >
                    {asset.location}
                  </span>
                </td>
                <td>{asset.description || 'N/A'}</td>
                <td>{asset.createdAt ? new Date(asset.createdAt).toLocaleDateString() : 'N/A'}</td>
                <td>{asset.updatedAt ? new Date(asset.updatedAt).toLocaleDateString() : 'N/A'}</td>
                <td>
                  <div className="action-buttons">
                    <button
                      className="btn-primary btn-small"
                      onClick={() => startEdit(asset)}
                    >
                      Edit
                    </button>
                    <button
                      className="btn-danger btn-small"
                      onClick={() => deleteAsset(asset.id)}
                    >
                      Delete
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>

        {assets.length === 0 && !loading && (
          <div className="empty-state">
            <p>No assets found. Add your first asset to get started!</p>
          </div>
        )}
      </div>

      {/* Assets Summary */}
      <div className="summary-section">
        <h3>Assets Summary</h3>
        <div className="summary-cards">
          <div className="summary-card">
            <h4>Total Assets</h4>
            <div className="summary-number">{assets.length}</div>
          </div>
          <div className="summary-card">
            <h4>Unique Locations</h4>
            <div className="summary-number">{uniqueLocations.length}</div>
          </div>
          <div className="summary-card">
            <h4>Most Common Location</h4>
            <div className="summary-text">
              {uniqueLocations.length > 0 ?
                uniqueLocations.reduce((a, b) =>
                  assets.filter(asset => asset.location === a).length >
                  assets.filter(asset => asset.location === b).length ? a : b
                ) : 'N/A'
              }
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AssetsList;