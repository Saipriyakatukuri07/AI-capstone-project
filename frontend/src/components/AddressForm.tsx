import { useState } from 'react'
import type { ChangeEvent } from 'react'
import { api } from '../api/endpoints'
import type { Address, AddressRequest } from '../api/types'
import { useFetch } from '../api/useFetch'
import ErrorMessage from './ErrorMessage'

export const EMPTY_ADDRESS: AddressRequest = {
  firstName: '',
  lastName: '',
  email: '',
  addressLine: '',
  city: '',
  state: '',
  pin: '',
  country: 'India',
  phoneCountryCode: '+91',
  phoneNumber: '',
}

const COUNTRY_CODES = ['+91', '+1', '+44']
const COUNTRIES = ['India', 'United States', 'United Kingdom']

function SavedAddressPicker({ onSelect }: { onSelect: (address: Address) => void }) {
  const addresses = useFetch(() => api.listAddresses(), [])

  function handleChange(e: ChangeEvent<HTMLSelectElement>) {
    const address = addresses.data?.find((a) => a.id === Number(e.target.value))
    if (address) onSelect(address)
  }

  return (
    <div className="field saved-address">
      <ErrorMessage error={addresses.error} />
      {addresses.data?.length === 0 ? (
        <p className="muted">You have no saved addresses yet.</p>
      ) : (
        <>
          <label htmlFor="saved-address">Saved address</label>
          <select id="saved-address" defaultValue="" onChange={handleChange}>
            <option value="" disabled>
              Select an address
            </option>
            {addresses.data?.map((a) => (
              <option key={a.id} value={a.id}>
                {a.firstName} {a.lastName}, {a.addressLine}, {a.city} - {a.pin}
              </option>
            ))}
          </select>
        </>
      )}
    </div>
  )
}

interface Props {
  value: AddressRequest
  onChange: (value: AddressRequest) => void
  onSelectSaved: (address: Address) => void
}

export default function AddressForm({ value, onChange, onSelectSaved }: Props) {
  const [useSaved, setUseSaved] = useState(false)

  const text = (key: keyof AddressRequest) => (e: ChangeEvent<HTMLInputElement | HTMLSelectElement>) =>
    onChange({ ...value, [key]: e.target.value })

  return (
    <section className="panel address-panel" aria-labelledby="address-heading">
      <h2 id="address-heading">Address</h2>
      <label className="checkbox">
        <input type="checkbox" checked={useSaved} onChange={(e) => setUseSaved(e.target.checked)} />
        Use Saved Address
      </label>
      {useSaved && <SavedAddressPicker onSelect={onSelectSaved} />}

      <div className="address-grid">
        <label className="field">
          <span>First Name</span>
          <input required maxLength={60} autoComplete="given-name" placeholder="First Name" value={value.firstName} onChange={text('firstName')} />
        </label>
        <label className="field">
          <span>Last Name</span>
          <input required maxLength={60} autoComplete="family-name" placeholder="Last Name" value={value.lastName} onChange={text('lastName')} />
        </label>
        <label className="field">
          <span>Address</span>
          <input required maxLength={200} autoComplete="street-address" placeholder="Address Line 2" value={value.addressLine} onChange={text('addressLine')} />
        </label>
        <label className="field span-2">
          <span>e-mail</span>
          <input type="email" required maxLength={150} autoComplete="email" placeholder="e-mail" value={value.email} onChange={text('email')} />
        </label>
        <label className="field">
          <span>City</span>
          <input required maxLength={80} autoComplete="address-level2" placeholder="City" value={value.city} onChange={text('city')} />
        </label>
        <label className="field">
          <span>Pin</span>
          <input required pattern="[0-9]{6}" title="6 digit pin code" inputMode="numeric" autoComplete="postal-code" placeholder="000000" value={value.pin} onChange={text('pin')} />
        </label>
        <div className="field span-2 phone-field">
          <label htmlFor="phone-code">Phone Number</label>
          <div className="phone-inputs">
            <select id="phone-code" aria-label="Country code" value={value.phoneCountryCode} onChange={text('phoneCountryCode')}>
              {COUNTRY_CODES.map((c) => <option key={c} value={c}>{c}</option>)}
            </select>
            <input
              aria-label="Phone number"
              required
              pattern="[0-9]{10}"
              title="10 digit phone number"
              inputMode="numeric"
              autoComplete="tel-national"
              placeholder="1234567890"
              value={value.phoneNumber}
              onChange={text('phoneNumber')}
            />
          </div>
        </div>
        <label className="field">
          <span>State</span>
          <input required maxLength={80} autoComplete="address-level1" placeholder="State" value={value.state} onChange={text('state')} />
        </label>
        <label className="field">
          <span>Country</span>
          <select required value={value.country} onChange={text('country')}>
            {COUNTRIES.map((c) => <option key={c} value={c}>{c}</option>)}
          </select>
        </label>
      </div>
    </section>
  )
}
