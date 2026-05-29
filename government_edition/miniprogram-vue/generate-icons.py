from PIL import Image, ImageDraw
import os

output_dir = os.path.join(os.path.dirname(__file__), 'src', 'static')
os.makedirs(output_dir, exist_ok=True)

def create_icon(filename, is_active=False):
    img = Image.new('RGBA', (81, 81), (255, 255, 255, 0))
    draw = ImageDraw.Draw(img)
    
    color = (26, 54, 93, 255) if is_active else (153, 153, 153, 255)
    
    if 'home' in filename:
        draw.rectangle([(16, 24), (36, 44)], outline=color, width=2)
        draw.rectangle([(16, 48), (36, 68)], outline=color, width=2)
        draw.rectangle([(40, 24), (60, 44)], outline=color, width=2)
        draw.rectangle([(64, 24), (72, 68)], outline=color, width=2)
    elif 'case' in filename:
        draw.rectangle([(20, 15), (61, 66)], outline=color, width=2)
        draw.line([(30, 28), (51, 28)], fill=color, width=2)
        draw.line([(30, 38), (51, 38)], fill=color, width=2)
        draw.line([(30, 48), (45, 48)], fill=color, width=2)
    elif 'warning' in filename:
        # 警告三角形
        draw.polygon([(40.5, 12), (68, 64), (13, 64)], outline=color, width=2)
        draw.line([(40.5, 28), (40.5, 48)], fill=color, width=3)
        draw.ellipse([(38.5, 52), (42.5, 56)], fill=color)
    elif 'profile' in filename:
        draw.ellipse([(28.5, 16), (52.5, 40)], outline=color, width=2)
        draw.arc([(20, 40), (61, 70)], 0, 180, fill=color, width=2)
    
    img.save(os.path.join(output_dir, filename), 'PNG')

for icon in ['home.png', 'home-active.png', 
             'case.png', 'case-active.png', 
             'warning.png', 'warning-active.png',
             'profile.png', 'profile-active.png']:
    is_active = 'active' in icon
    create_icon(icon, is_active)
    print(f'Created: {icon}')

print('All icons created!')
