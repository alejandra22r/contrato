import { ChangeEvent, FormEvent, useState } from 'react'
import './App.css'

interface FormData {
  tenantName: string
  tenantDni: string
  landlordName: string
  landlordDni: string
  propertyAddress: string
  rentAmount: string
  depositAmount: string
  paymentFrequency: string
  startDate: string
  endDate: string
  specialClauses: string
}

interface FormErrors {
  [key: string]: string
}

function App() {
  const [formData, setFormData] = useState<FormData>({
    tenantName: '',
    tenantDni: '',
    landlordName: '',
    landlordDni: '',
    propertyAddress: '',
    rentAmount: '',
    depositAmount: '',
    paymentFrequency: 'Mensual',
    startDate: '',
    endDate: '',
    specialClauses: ''
  })

  const [errors, setErrors] = useState<FormErrors>({})
  const [loading, setLoading] = useState(false)
  const [success, setSuccess] = useState(false)
  const [errorMsg, setErrorMsg] = useState('')

  const handleChange = (e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>) => {
    setFormData({ ...formData, [e.target.name]: e.target.value })
    setErrors(prev => ({ ...prev, [e.target.name]: '' }))
    setSuccess(false)
    setErrorMsg('')
  }

  const validate = (): boolean => {
    const newErrors: FormErrors = {}
    if (!formData.tenantName.trim()) newErrors.tenantName = 'El nombre del inquilino es obligatorio'
    if (!formData.landlordName.trim()) newErrors.landlordName = 'El nombre del arrendador es obligatorio'
    if (!formData.propertyAddress.trim()) newErrors.propertyAddress = 'La dirección es obligatoria'
    if (!formData.rentAmount.trim()) newErrors.rentAmount = 'El monto de alquiler es obligatorio'
    if (!formData.startDate) newErrors.startDate = 'La fecha de inicio es obligatoria'
    if (!formData.endDate) newErrors.endDate = 'La fecha de fin es obligatoria'
    if (formData.startDate && formData.endDate && formData.startDate >= formData.endDate) {
      newErrors.endDate = 'La fecha de fin debe ser posterior a la de inicio'
    }
    setErrors(newErrors)
    return Object.keys(newErrors).length === 0
  }

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setSuccess(false)
    setErrorMsg('')

    if (!validate()) return

    setLoading(true)
    try {
      const response = await fetch('/api/generate-contract', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(formData)
      })

      if (!response.ok) {
        const errorData = await response.json().catch(() => ({}))
        throw new Error(errorData.message || `Error del servidor: ${response.status}`)
      }

      const blob = await response.blob()
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = 'contrato.docx'
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      window.URL.revokeObjectURL(url)
      setSuccess(true)
    } catch (err: any) {
      setErrorMsg(err.message || 'Error al generar el contrato. Verifique que el servidor esté corriendo.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="App">
      <header className="app-header">
        <h1>Generador de Contratos de Alquiler</h1>
        <p className="subtitle">Complete los datos para generar su contrato profesional</p>
      </header>

      {success && (
        <div className="alert alert-success">
          ✅ Contrato generado y descargado exitosamente.
        </div>
      )}

      {errorMsg && (
        <div className="alert alert-error">
          ❌ {errorMsg}
        </div>
      )}

      <form onSubmit={handleSubmit} noValidate>
        <fieldset>
          <legend>Datos del Inquilino</legend>
          <div className="form-group">
            <label htmlFor="tenantName">Nombre completo *</label>
            <input id="tenantName" name="tenantName" placeholder="Ej: Juan Pérez" value={formData.tenantName} onChange={handleChange} />
            {errors.tenantName && <span className="error-text">{errors.tenantName}</span>}
          </div>
          <div className="form-group">
            <label htmlFor="tenantDni">DNI / Documento</label>
            <input id="tenantDni" name="tenantDni" placeholder="Ej: 12345678" value={formData.tenantDni} onChange={handleChange} />
          </div>
        </fieldset>

        <fieldset>
          <legend>Datos del Arrendador</legend>
          <div className="form-group">
            <label htmlFor="landlordName">Nombre completo *</label>
            <input id="landlordName" name="landlordName" placeholder="Ej: María García" value={formData.landlordName} onChange={handleChange} />
            {errors.landlordName && <span className="error-text">{errors.landlordName}</span>}
          </div>
          <div className="form-group">
            <label htmlFor="landlordDni">DNI / Documento</label>
            <input id="landlordDni" name="landlordDni" placeholder="Ej: 87654321" value={formData.landlordDni} onChange={handleChange} />
          </div>
        </fieldset>

        <fieldset>
          <legend>Datos de la Propiedad</legend>
          <div className="form-group">
            <label htmlFor="propertyAddress">Dirección completa *</label>
            <input id="propertyAddress" name="propertyAddress" placeholder="Ej: Calle Principal 123, Apartamento 4B" value={formData.propertyAddress} onChange={handleChange} />
            {errors.propertyAddress && <span className="error-text">{errors.propertyAddress}</span>}
          </div>
        </fieldset>

        <fieldset>
          <legend>Términos del Alquiler</legend>
          <div className="form-row">
            <div className="form-group">
              <label htmlFor="rentAmount">Monto de alquiler *</label>
              <input id="rentAmount" name="rentAmount" type="number" min="0" placeholder="Ej: 1500" value={formData.rentAmount} onChange={handleChange} />
              {errors.rentAmount && <span className="error-text">{errors.rentAmount}</span>}
            </div>
            <div className="form-group">
              <label htmlFor="depositAmount">Depósito de garantía</label>
              <input id="depositAmount" name="depositAmount" type="number" min="0" placeholder="Ej: 1500" value={formData.depositAmount} onChange={handleChange} />
            </div>
          </div>
          <div className="form-group">
            <label htmlFor="paymentFrequency">Frecuencia de pago</label>
            <select id="paymentFrequency" name="paymentFrequency" value={formData.paymentFrequency} onChange={handleChange}>
              <option value="Mensual">Mensual</option>
              <option value="Bimestral">Bimestral</option>
              <option value="Trimestral">Trimestral</option>
              <option value="Semestral">Semestral</option>
              <option value="Anual">Anual</option>
            </select>
          </div>
          <div className="form-row">
            <div className="form-group">
              <label htmlFor="startDate">Fecha de inicio *</label>
              <input id="startDate" name="startDate" type="date" value={formData.startDate} onChange={handleChange} />
              {errors.startDate && <span className="error-text">{errors.startDate}</span>}
            </div>
            <div className="form-group">
              <label htmlFor="endDate">Fecha de fin *</label>
              <input id="endDate" name="endDate" type="date" value={formData.endDate} onChange={handleChange} />
              {errors.endDate && <span className="error-text">{errors.endDate}</span>}
            </div>
          </div>
        </fieldset>

        <fieldset>
          <legend>Cláusulas Adicionales</legend>
          <div className="form-group">
            <label htmlFor="specialClauses">Cláusulas especiales (opcional)</label>
            <textarea id="specialClauses" name="specialClauses" rows={4} placeholder="Ingrese cualquier cláusula adicional..." value={formData.specialClauses} onChange={handleChange} />
          </div>
        </fieldset>

        <button type="submit" disabled={loading} className="submit-btn">
          {loading ? (
            <>
              <span className="spinner"></span>
              Generando contrato...
            </>
          ) : (
            'Generar Contrato'
          )}
        </button>
      </form>

      <footer className="app-footer">
        <p>© {new Date().getFullYear()} Generador de Contratos. Todos los derechos reservados.</p>
      </footer>
    </div>
  )
}

export default App
