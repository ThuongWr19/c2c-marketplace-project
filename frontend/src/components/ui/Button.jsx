const Button = ({
  children,
  variant = 'primary',
  disabled = false,
  isLoading = false,
  className = '',
  ...props
}) => {
  const base =
    'inline-flex items-center justify-center rounded-md px-4 py-2 text-sm font-medium trasition-colors focus:outline-none focus:ring-2 focus:ring-offset-2 disable:cursor-not-allowed disable:opacity-50'

  const variants = {
    primary: 'bg-blue-600 text-white hover:bg-blue-700 focus:ring-blue-500',
    secondary:
      'bg-gray-200 text-gray-900 hover:bg-gray-300 focus:ring-gray-400',
    danger: 'bg-red-600 text-white hover:bg-red-700 focus:ring-red-500',
  }
  return (
    <button
      className={`${base} ${variants[variant]} ${className}`}
      disabled={disabled || isLoading}
      {...props}
    >
      {isLoading && (
        <span className="mr-2 h-4 w-4 animate-spin border-2 border-white border-t-transparent" />
      )}
      {children}
    </button>
  )
}
export default Button
