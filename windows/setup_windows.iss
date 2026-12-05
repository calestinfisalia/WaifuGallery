#define AppName "Waifu Gallery"
#ifndef AppVersion
  #define AppVersion "0.1.30"
#endif
#ifndef WindowsDistDir
  #define WindowsDistDir "dist\Waifu Gallery"
#endif
#ifndef OutputDir
  #define OutputDir "dist-release"
#endif

[Setup]
AppId={{92DCD184-6B4A-4B3E-B461-7A6E91F1B0D5}
AppName={#AppName}
AppVersion={#AppVersion}
AppPublisher=Fisalia Cantarella
DefaultDirName={localappdata}\Programs\Waifu Gallery
DefaultGroupName={#AppName}
DisableProgramGroupPage=yes
UsePreviousAppDir=yes
UninstallDisplayIcon={app}\Waifu Gallery.exe
SetupIconFile=waifu_gallery\assets\waifugallery.ico
WizardImageFile=installer_assets\wizard-mascot.png
WizardSmallImageFile=installer_assets\wizard-small.png
WizardBackImageFile=installer_assets\wizard-background.png
WizardImageBackColor=#07182b
WizardBackColor=#07182b
WizardBackImageOpacity=210
LicenseFile=..\LICENSE
OutputDir={#OutputDir}
OutputBaseFilename=WaifuGallery-Setup-x64
ArchitecturesAllowed=x64
ArchitecturesInstallIn64BitMode=x64
PrivilegesRequired=lowest
CloseApplications=yes
CloseApplicationsFilter=Waifu Gallery.exe
RestartApplications=no
WizardStyle=modern dark polar includetitlebar
Compression=lzma2/ultra64
SolidCompression=yes
Uninstallable=yes

[Tasks]
Name: "desktopicon"; Description: "Create a desktop shortcut"; GroupDescription: "Additional shortcuts:"; Flags: unchecked

[Files]
Source: "{#WindowsDistDir}\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs
Source: "..\LICENSE"; DestDir: "{app}"; DestName: "LICENSE.txt"; Flags: ignoreversion

[Icons]
Name: "{autoprograms}\{#AppName}"; Filename: "{app}\Waifu Gallery.exe"; AppUserModelID: "Fisalia.WaifuGallery"
Name: "{autodesktop}\{#AppName}"; Filename: "{app}\Waifu Gallery.exe"; AppUserModelID: "Fisalia.WaifuGallery"; Tasks: desktopicon

[Run]
Filename: "{app}\Waifu Gallery.exe"; Description: "Launch Waifu Gallery"; Flags: nowait postinstall skipifsilent

[Code]
function InitializeSetup(): Boolean;
var
  ExistingVersion: String;
  UninstallKey: String;
begin
  UninstallKey := 'Software\Microsoft\Windows\CurrentVersion\Uninstall\{92DCD184-6B4A-4B3E-B461-7A6E91F1B0D5}_is1';
  if RegQueryStringValue(HKCU, UninstallKey, 'DisplayVersion', ExistingVersion) then
  begin
    Result := MsgBox(
      'Waifu Gallery ' + ExistingVersion + ' is already installed.' + #13#10 + #13#10 +
      'Continue to update the existing installation? App settings and downloaded files will be kept.',
      mbConfirmation, MB_YESNO) = IDYES;
  end
  else
    Result := True;
end;
