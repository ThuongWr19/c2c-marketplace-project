import { forwardRef, useState } from 'react'
import Input from './Input'
import { Eye, EyeOff } from 'lucide-react'

const PasswordInput = forwardRef(({ className = '', ...props }, ref) => {
  const [showPassword, setShowPassword] = useState(false)

  return (
    <div className="relative">
      <Input
        ref={ref}
        type={showPassword ? 'text' : 'password'}
        className={`pr-10 ${className}`}
        {...props}
      />
      <button
        type="button"
        tabIndex={-1}
        className="absolute top-1/2 right-3 -translate-y-1/2 text-gray-400 hover:text-gray-600"
        onClick={() => setShowPassword(!showPassword)}
        aria-label={showPassword ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'}
      >
        {showPassword ? <Eye /> : <EyeOff />}
      </button>
    </div>
  )
})

PasswordInput.displayName = 'PasswordInput'

export default PasswordInput
