import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'

import Button from '../../components/ui/Button'
import FormField from '../../components/ui/FormField'
import Input from '../../components/ui/Input'
import PasswordInput from '../../components/ui/PasswordInput'
import { registerSchema } from '../../schemas/authSchema'

const RegisterForm = ({ onSubmit, isSubmitting, serverError }) => {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({
    resolver: zodResolver(registerSchema),
    defaultValues: { email: '', password: '', displayName: '' },
  })
  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
      {serverError && (
        <div
          className="rounded-md bg-red-50 p-3 text-sm text-red-700"
          role="alert"
        >
          {serverError}
        </div>
      )}
      <FormField label="Email" error={errors.email?.message}>
        <Input
          type="email"
          placeholder="you@example.com"
          autoComplete="email"
          {...register('email')}
        />
      </FormField>

      <FormField label="Tên hiển thị" error={errors.displayName?.message}>
        <Input
          type="text"
          placeholder="Nguyễn Văn A"
          autoComplete="name"
          {...register('displayName')}
        />
      </FormField>
      <FormField label="Mật khẩu" error={errors.password?.message}>
        <PasswordInput
          placeholder="Ít nhất 8 ký tự"
          autoComplete="new-password"
          {...register('password')}
        />
      </FormField>
      <Button
        type="submit"
        isLoading={isSubmitting}
        disabled={isSubmitting}
        className="w-full"
      >
        Đăng ký
      </Button>
    </form>
  )
}
export default RegisterForm
