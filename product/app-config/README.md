# تنظیمات محصول حکم‌دونی

تنظیمات هویت این محصول در product.properties قرار دارد:

- product.name: نام نمایشی برنامه
- product.applicationId: شناسه یکتای اندروید؛ پس از انتشار عمومی تغییر نکند
- product.brand.primary: رنگ اصلی برند
- product.update.owner و product.update.repository: مخزن انتشار همین محصول
- product.update.channel: stable یا beta
- product.modules: فهرست ماژول‌های فعال در ساخت

حکم‌دونی مخزن مستقل است. برای امضای نسخه‌های انتشار، فقط کلید امضای اختصاصی حکم‌دونی را در GitHub Actions Secrets نگهداری کنید. از کلید یا اسرار RSLAPP استفاده نکنید.
