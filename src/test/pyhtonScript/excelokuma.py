import pandas as pd
from datetime import datetime


# Kullanılan sürüm Python 3.11.5
# pip show pandas
# Name: pandas
# Version: 2.1.1
#  pip 23.2.1 from C:\Python311\Lib\site-packages\pip (python 3.11)


# Create a datetime object
now = datetime.now()

# Convert the datetime object to a string with a specific format
formatted_date = now.strftime("%m-%Y")

# Excel dosyasını okuma
dosya_adı = "C:/Users/Yns\Desktop/VJ1_DENEME/Melasoft/src/test/resources/files/{}-commandsheet.xlsx".format(formatted_date)
print(dosya_adı)
veriler = pd.read_excel(dosya_adı)

# Aynı dosya adıyla kaydetme (mevcut dosyanın üzerine yazar)
veriler.to_excel(dosya_adı, index=False)